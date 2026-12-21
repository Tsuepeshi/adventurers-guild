[CmdletBinding()]
param(
    [ValidateSet("auto", "docker", "local")]
    [string]$Mode = "auto",
    [int]$DbPort = 0,
    [string]$DbHost = "localhost",
    [string]$TomcatHome = "",
    [switch]$SkipBuild,
    [switch]$InitDb,
    [string]$PgSuperUser = "postgres"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

function Write-Step([string]$Text) {
    Write-Host "==> $Text" -ForegroundColor Cyan
}

function Fail([string]$Text) {
    Write-Host "ОШИБКА: $Text" -ForegroundColor Red
    exit 1
}

function Test-DockerAvailable {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
        return $false
    }
    & cmd.exe /c "docker info >NUL 2>&1"
    return ($LASTEXITCODE -eq 0)
}

function Wait-Http200([string]$Url, [int]$TimeoutSeconds = 90) {
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        try {
            $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 5
            if ($response.StatusCode -eq 200) {
                return $true
            }
        } catch {
        }
        Start-Sleep -Seconds 2
    }
    return $false
}

function Find-JavaHome {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
        return $env:JAVA_HOME
    }
    $javaCmd = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($javaCmd) {
        $javaHome = Split-Path -Parent (Split-Path -Parent $javaCmd.Source)
        if (Test-Path (Join-Path $javaHome "bin\java.exe")) {
            return $javaHome
        }
    }
    foreach ($candidate in @(
        (Join-Path $env:ProgramFiles "Java\jdk-17"),
        (Join-Path $env:ProgramFiles "Java\jdk-21")
    )) {
        if ($candidate -and (Test-Path (Join-Path $candidate "bin\java.exe"))) {
            return $candidate
        }
    }
    $found = Get-ChildItem (Join-Path $env:ProgramFiles "Java") -Directory -Filter "jdk-*" -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($found) {
        return $found.FullName
    }
    return $null
}

function Find-MavenCmd {
    $cmd = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    if (-not $cmd) {
        $cmd = Get-Command mvn -ErrorAction SilentlyContinue
    }
    if ($cmd) {
        return $cmd.Source
    }
    $patterns = @(
        (Join-Path $env:ProgramFiles "JetBrains\*\plugins\maven\lib\maven3\bin\mvn.cmd"),
        (Join-Path $env:ProgramFiles "apache-maven-*\bin\mvn.cmd")
    )
    foreach ($pattern in $patterns) {
        $found = Get-ChildItem -Path $pattern -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($found) {
            return $found.FullName
        }
    }
    return $null
}

function Find-Psql {
    $cmd = Get-Command psql.exe -ErrorAction SilentlyContinue
    if ($cmd) {
        return $cmd.Source
    }
    $found = Get-ChildItem -Path (Join-Path $env:ProgramFiles "PostgreSQL\*\bin\psql.exe") -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($found) {
        return $found.FullName
    }
    return $null
}

function Test-TcpPort([string]$HostName, [int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $iar = $client.BeginConnect($HostName, $Port, $null, $null)
        if (-not $iar.AsyncWaitHandle.WaitOne(500)) {
            return $false
        }
        $client.EndConnect($iar)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Test-PostgresConnection([string]$Psql, [string]$HostName, [int]$Port) {
    if (-not $Psql) {
        return $false
    }
    $dbUser = if ($env:DB_USER) { $env:DB_USER } else { "guild_user" }
    $dbPassword = if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "guild_password" }
    $oldPassword = $env:PGPASSWORD
    $env:PGPASSWORD = $dbPassword
    try {
        & $Psql -h $HostName -p $Port -U $dbUser -d guild_db -t -A -c "SELECT 1" 2>$null | Out-Null
        return ($LASTEXITCODE -eq 0)
    } catch {
        return $false
    } finally {
        if ($null -eq $oldPassword) {
            Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
        } else {
            $env:PGPASSWORD = $oldPassword
        }
    }
}

function Resolve-LocalDatabase {
    if ($env:DB_URL -and $DbPort -eq 0) {
        Write-Step "Использую DB_URL из окружения: $env:DB_URL"
        return $env:DB_URL
    }

    $psql = Find-Psql
    $ports = @()
    if ($DbPort -gt 0) {
        $ports = @($DbPort)
    } else {
        $ports = @(5432, 5433)
    }

    if ($psql) {
        foreach ($port in $ports) {
            if (Test-PostgresConnection $psql $DbHost $port) {
                $url = "jdbc:postgresql://${DbHost}:${port}/guild_db"
                $env:DB_URL = $url
                Write-Step "Найдена PostgreSQL с базой guild_db на ${DbHost}:$port"
                return $url
            }
        }
    } else {
        foreach ($port in $ports) {
            if (Test-TcpPort $DbHost $port) {
                $url = "jdbc:postgresql://${DbHost}:${port}/guild_db"
                $env:DB_URL = $url
                Write-Step "PostgreSQL слушает ${DbHost}:$port (psql не найден, проверьте базу guild_db вручную)"
                return $url
            }
        }
    }

    if ($InitDb) {
        if (-not $psql) {
            Fail "psql не найден, инициализация базы невозможна. Установите PostgreSQL или используйте -Mode docker."
        }
        $initPort = 0
        if ($DbPort -gt 0) {
            $initPort = $DbPort
        } else {
            foreach ($candidate in @(5432, 5433)) {
                if (Test-TcpPort $DbHost $candidate) {
                    $initPort = $candidate
                    break
                }
            }
        }
        if ($initPort -eq 0) {
            Fail "PostgreSQL не отвечает на ${DbHost}:5432/5433. Запустите сервис PostgreSQL."
        }
        Write-Step "Инициализирую базу через init_db.sql на порту $initPort (может потребоваться пароль $PgSuperUser)"
        & $psql -h $DbHost -p $initPort -U $PgSuperUser -f (Join-Path $Root "init_db.sql")
        if ($LASTEXITCODE -ne 0) {
            Fail "Не удалось выполнить init_db.sql."
        }
        if (Test-PostgresConnection $psql $DbHost $initPort) {
            $url = "jdbc:postgresql://${DbHost}:${initPort}/guild_db"
            $env:DB_URL = $url
            Write-Step "База guild_db создана на ${DbHost}:$initPort"
            return $url
        }
        Fail "После init_db.sql не удалось подключиться к guild_db."
    }

    Fail "Не удалось подключиться к guild_db. Запустите PostgreSQL или используйте -Mode docker. Для первичной настройки локальной базы выполните: .\run.ps1 -Mode local -InitDb"
}

function Find-TomcatHome {
    if ($TomcatHome -and (Test-Path (Join-Path $TomcatHome "bin\catalina.bat"))) {
        return (Resolve-Path $TomcatHome).Path
    }
    if ($env:CATALINA_HOME -and (Test-Path (Join-Path $env:CATALINA_HOME "bin\catalina.bat"))) {
        return $env:CATALINA_HOME
    }
    $patterns = @(
        (Join-Path (Split-Path -Parent $Root) "tools\apache-tomcat-*"),
        (Join-Path $Root "tools\apache-tomcat-*"),
        (Join-Path $Root "apache-tomcat-*"),
        "C:\apache-tomcat-*"
    )
    foreach ($pattern in $patterns) {
        $dirs = Get-ChildItem -Path $pattern -Directory -ErrorAction SilentlyContinue
        foreach ($dir in $dirs) {
            if (Test-Path (Join-Path $dir.FullName "bin\catalina.bat")) {
                return $dir.FullName
            }
        }
    }
    return $null
}

function Stop-TomcatOnPort8080 {
    $conn = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $conn) {
        return
    }
    $proc = Get-CimInstance Win32_Process -Filter "ProcessId = $($conn.OwningProcess)" -ErrorAction SilentlyContinue
    if ($proc -and $proc.CommandLine -match "tomcat|catalina") {
        Write-Step "Останавливаю запущенный Tomcat (PID $($conn.OwningProcess))"
        Stop-Process -Id $conn.OwningProcess -Force
        Start-Sleep -Seconds 2
        return
    }
    Fail "Порт 8080 занят другим процессом (PID $($conn.OwningProcess)). Освободите порт и повторите."
}

function Invoke-DockerMode {
    if (-not (Test-DockerAvailable)) {
        Fail "Docker не найден или Docker Desktop не запущен."
    }
    Write-Step "Собираю и запускаю приложение и PostgreSQL через Docker Compose"
    & docker compose up -d --build
    if ($LASTEXITCODE -ne 0) {
        Fail "docker compose завершился с ошибкой."
    }
    Write-Step "Ожидаю запуск приложения (это может занять до пары минут при первой сборке)"
    if (-not (Wait-Http200 "http://localhost:8080/guild-web/" 180)) {
        Fail "Приложение не ответило по адресу http://localhost:8080/guild-web/. Логи: docker compose logs app"
    }
    Write-Host ""
    Write-Host "Готово! Приложение: http://localhost:8080/guild-web/" -ForegroundColor Green
    Write-Host "Аккаунты: worker / worker123, adventurer / adventurer123"
    Write-Host "Остановить: docker compose down"
}

function Invoke-LocalMode {
    Write-Step "Локальный запуск без Docker"

    $javaHome = Find-JavaHome
    if (-not $javaHome) {
        Fail "Java 17+ не найдена. Установите JDK 17 и задайте JAVA_HOME."
    }
    $env:JAVA_HOME = $javaHome
    Write-Step "JAVA_HOME: $javaHome"

    if (-not $env:DB_USER) {
        $env:DB_USER = "guild_user"
    }
    if (-not $env:DB_PASSWORD) {
        $env:DB_PASSWORD = "guild_password"
    }

    Resolve-LocalDatabase | Out-Null

    if (-not $SkipBuild) {
        $mvn = Find-MavenCmd
        if (-not $mvn) {
            Fail "Maven не найден. Установите Maven 3.8+ или добавьте его в PATH."
        }
        Write-Step "Собираю проект: mvn -q -DskipTests package"
        & $mvn -q -DskipTests package
        if ($LASTEXITCODE -ne 0) {
            Fail "Сборка Maven завершилась с ошибкой."
        }
    } else {
        Write-Step "Сборка пропущена (-SkipBuild)"
    }

    $war = Join-Path $Root "guild-web\target\guild-web.war"
    if (-not (Test-Path $war)) {
        Fail "Не найден $war. Соберите проект без -SkipBuild."
    }

    $tomcat = Find-TomcatHome
    if (-not $tomcat) {
        Fail "Apache Tomcat 10.1 не найден. Установите Tomcat 10.1, задайте CATALINA_HOME или передайте -TomcatHome <путь>."
    }

    Stop-TomcatOnPort8080

    $env:CATALINA_HOME = $tomcat
    $env:CATALINA_BASE = $tomcat
    Write-Step "Разворачиваю WAR в $tomcat\webapps"
    Copy-Item -LiteralPath $war -Destination (Join-Path $tomcat "webapps\guild-web.war") -Force
    Remove-Item -LiteralPath (Join-Path $tomcat "webapps\guild-web") -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item -LiteralPath (Join-Path $tomcat "work\Catalina\localhost\guild-web") -Recurse -Force -ErrorAction SilentlyContinue

    $outLog = Join-Path $tomcat "logs\catalina-run.out"
    $errLog = Join-Path $tomcat "logs\catalina-run.err"
    Write-Step "Запускаю Tomcat"
    Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "`"$tomcat\bin\catalina.bat`" run" `
        -WorkingDirectory $tomcat -WindowStyle Hidden `
        -RedirectStandardOutput $outLog -RedirectStandardError $errLog | Out-Null

    Write-Step "Ожидаю ответ приложения"
    if (-not (Wait-Http200 "http://localhost:8080/guild-web/" 90)) {
        Fail "Tomcat не поднял приложение за 90 секунд. Смотрите логи: $outLog и $errLog"
    }
    Write-Host ""
    Write-Host "Готово! Приложение: http://localhost:8080/guild-web/" -ForegroundColor Green
    Write-Host "База: $env:DB_URL"
    Write-Host "Аккаунты: worker / worker123, adventurer / adventurer123"
}

if ($Mode -eq "auto") {
    if (Test-DockerAvailable) {
        $Mode = "docker"
    } else {
        $Mode = "local"
    }
    Write-Step "Режим автоопределения: $Mode"
}

if ($Mode -eq "docker") {
    Invoke-DockerMode
} else {
    Invoke-LocalMode
}
