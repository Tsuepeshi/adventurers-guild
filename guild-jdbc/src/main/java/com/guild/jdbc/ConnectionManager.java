package com.guild.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionManager {

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private final String url;
    private final String user;
    private final String password;

    public ConnectionManager() {
        Properties props = loadProperties();
        this.url = getConfigValue("DB_URL", props.getProperty("db.url"));
        this.user = getConfigValue("DB_USER", props.getProperty("db.user"));
        this.password = getConfigValue("DB_PASSWORD", props.getProperty("db.password"));
    }

    public ConnectionManager(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить db.properties", e);
        }
        return props;
    }

    private String getConfigValue(String envKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal : defaultValue;
    }
}
