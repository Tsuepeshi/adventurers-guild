package com.guild.migration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MigrationRunner {

    private static final String MIGRATIONS_DIR = "db/migration";
    private static final Pattern VERSION_PATTERN = Pattern.compile("^V(\\d+)__.*\\.sql$");

    private final String url;
    private final String user;
    private final String password;

    public MigrationRunner(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public void migrate() {
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            ensureSchemaMigrationsTable(connection);
            Set<String> appliedVersions = loadAppliedVersions(connection);
            List<MigrationScript> scripts = discoverMigrationScripts();

            for (MigrationScript script : scripts) {
                if (appliedVersions.contains(script.version())) {
                    continue;
                }
                applyMigration(connection, script);
            }
        } catch (SQLException | IOException | URISyntaxException e) {
            throw new RuntimeException("Ошибка при выполнении миграций БД: " + e.getMessage(), e);
        }
    }

    private void ensureSchemaMigrationsTable(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS schema_migrations (
                    version VARCHAR(50) PRIMARY KEY,
                    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    private Set<String> loadAppliedVersions(Connection connection) throws SQLException {
        Set<String> versions = new HashSet<>();
        String sql = "SELECT version FROM schema_migrations";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                versions.add(rs.getString("version"));
            }
        }
        return versions;
    }

    private List<MigrationScript> discoverMigrationScripts() throws IOException, URISyntaxException {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL dirUrl = classLoader.getResource(MIGRATIONS_DIR);
        if (dirUrl == null) {
            throw new IllegalStateException("Папка миграций не найдена в classpath: " + MIGRATIONS_DIR);
        }

        List<String> fileNames = new ArrayList<>();
        if ("file".equals(dirUrl.getProtocol())) {
            Path dirPath = Paths.get(dirUrl.toURI());
            try (Stream<Path> paths = Files.list(dirPath)) {
                fileNames = paths
                        .filter(Files::isRegularFile)
                        .map(p -> p.getFileName().toString())
                        .collect(Collectors.toList());
            }
        } else if ("jar".equals(dirUrl.getProtocol())) {
            JarURLConnection jarConn = (JarURLConnection) dirUrl.openConnection();
            try (JarFile jarFile = jarConn.getJarFile()) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (!entry.isDirectory() && name.startsWith(MIGRATIONS_DIR + "/")) {
                        fileNames.add(name.substring((MIGRATIONS_DIR + "/").length()));
                    }
                }
            }
        }

        List<MigrationScript> scripts = new ArrayList<>();
        for (String fileName : fileNames) {
            Matcher matcher = VERSION_PATTERN.matcher(fileName);
            if (matcher.matches()) {
                int numericVersion = Integer.parseInt(matcher.group(1));
                String version = "V" + numericVersion;
                String sqlContent = readResource(classLoader, MIGRATIONS_DIR + "/" + fileName);
                scripts.add(new MigrationScript(numericVersion, version, fileName, sqlContent));
            }
        }

        scripts.sort(Comparator.comparingInt(MigrationScript::numericVersion));
        return scripts;
    }

    private String readResource(ClassLoader classLoader, String resourcePath) throws IOException {
        try (InputStream is = classLoader.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Не удалось прочитать ресурс: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    private void applyMigration(Connection connection, MigrationScript script) throws SQLException {
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(script.sql());
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO schema_migrations (version, applied_at) VALUES (?, CURRENT_TIMESTAMP)")) {
                ps.setString(1, script.version());
                ps.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw new SQLException("Откат миграции " + script.fileName() + ": " + e.getMessage(), e);
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private record MigrationScript(int numericVersion, String version, String fileName, String sql) {}
}
