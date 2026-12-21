# Adventurers Guild

Веб-приложение для управления гильдией искателей приключений. Позволяет регистрировать филиалы гильдии и героев, обучать персонажей навыкам, размещать заказы на доске квестов, заключать контракты, повышать ранги и вести учёт трофеев.

Проект состоит из пяти Maven-модулей:

* **`guild-core`** — модели предметной области, бизнес-логика в `GuildService` и `AuthService`, интерфейсы репозиториев, реализации в оперативной памяти, хеширование паролей.
* **`guild-db-migration`** — собственный механизм миграций базы данных. При запуске проверяет таблицу `schema_migrations` и последовательно накатывает SQL-скрипты из `src/main/resources/db/migration/` в транзакциях.
* **`guild-jdbc`** — JDBC-реализации всех репозиториев, работа с `PreparedStatement` и `ResultSet`, связь «многие ко многим» через `hero_skills`, настройки подключения из `db.properties`.
* **`guild-cli`** — консольный интерфейс с меню и командами.
* **`guild-web`** — веб-интерфейс на Servlet 6.0 + JSP 3.1 + JSTL: публичные страницы, авторизация с ролями, личный кабинет искателя и админка работника гильдии.

## Возможности веб-приложения

* Главная страница — полноэкранное главное меню с быстрым переходом в разделы.
* Публичные страницы: доска квестов с фильтром по статусу и взятием квеста искателем, реестр героев с фильтрами по имени, классу, рангу и филиалу, филиалы с поиском и страницей филиала (его герои и квесты), досье героя.
* Авторизация с ролями `WORKER` (работник гильдии) и `ADVENTURER` (искатель приключений).
* Защита разделов через фильтр `AuthFilter`: аноним отправляется на `/login`, чужая роль получает `403`.
* **Кабинет искателя** `/cabinet`: досье героя, навыки, контракты, трофеи и переход к доске квестов.
* **Админка** `/admin`: управление филиалами, регистрация героев и навыков, создание и удаление квестов, назначение и завершение контрактов, повышение рангов, трофеи; формы сгруппированы в сворачиваемые блоки.
* Все изменяющие действия выполняются через `POST` по схеме POST → Redirect → GET с flash-сообщениями в сессии.
* Пользовательский ввод экранируется через `<c:out>`, пароли хранятся в виде PBKDF2-хешей.
* Единое оформление: тёмная «гильдейская» тема, пергаментные карточки квестов, пиксельные иконки классов, рангов и трофеев.

## Требования

* Java 17+
* Maven 3.8+
* PostgreSQL 15+ или Docker
* Apache Tomcat 10.1+ (Jakarta EE 10) для запуска веб-приложения

## Быстрый запуск (автоматизация)

В корне проекта есть скрипт `run.ps1` для Windows PowerShell и `.bat`-обёртки:

* `run.bat` — автоматический выбор: если Docker установлен и запущен, поднимает всё через Docker Compose, иначе запускает локально (PostgreSQL + Tomcat);
* `run-docker.bat` или `.\run.ps1 -Mode docker` — запуск через Docker;
* `run-local.bat` или `.\run.ps1 -Mode local` — запуск без Docker.

### Режим Docker

```powershell
.\run.ps1 -Mode docker
```

Скрипт выполняет `docker compose up -d --build`, поднимает PostgreSQL и приложение в Tomcat 10.1, ждёт ответа приложения и печатает адрес. Остановить:

```powershell
docker compose down
```

### Режим без Docker

Нужны установленные PostgreSQL и Apache Tomcat 10.1 (плюс JDK 17 и Maven). Скрипт:

1. находит `JAVA_HOME` и Maven;
2. ищет PostgreSQL с базой `guild_db` на портах `5432` и `5433` (или берёт порт из `-DbPort`);
3. собирает `guild-web.war`;
4. находит Tomcat 10.1 (`CATALINA_HOME`, папка `tools\apache-tomcat-*` или параметр `-TomcatHome`);
5. разворачивает WAR, перезапускает Tomcat и ждёт ответа приложения.

```powershell
.\run.ps1 -Mode local
```

Полезные параметры:

* `-DbPort 5432` — указать порт PostgreSQL явно;
* `-TomcatHome C:\path\to\apache-tomcat-10.1` — указать Tomcat явно;
* `-SkipBuild` — не пересобирать WAR;
* `-InitDb` — если база ещё не создана, выполнить `init_db.sql` от суперпользователя PostgreSQL (пароль спросит `psql`).

Если скрипт не находит базу, выполните первичную настройку:

```powershell
.\run.ps1 -Mode local -InitDb
```

## База данных

По умолчанию модуль `guild-jdbc` подключается к базе из файла `guild-jdbc/src/main/resources/db.properties`:

```properties
db.url=jdbc:postgresql://localhost:5433/guild_db
db.user=guild_user
db.password=guild_password
```

Параметры можно переопределить переменными окружения `DB_URL`, `DB_USER`, `DB_PASSWORD` — именно так поступает `run.ps1`: для Docker-контейнера он не требуется, а в локальном режиме скрипт сам выставляет `DB_URL` под найденный порт.

### Вариант 1 — через Docker Compose

```bash
docker compose up -d --build
```

`docker-compose.yml` собирает приложение по `Dockerfile` (многоступенчатая сборка Maven + Tomcat 10.1) и поднимает PostgreSQL. Приложение доступно на `http://localhost:8080/guild-web/`, база — на `localhost:5432` (`guild_db`, `guild_user`, `guild_password`). Если нужна только база (а приложение запускается вручную):

```bash
docker compose up -d postgres
```

### Вариант 2 — существующий PostgreSQL

От имени суперпользователя выполните `init_db.sql`:

```bash
psql -U postgres -f init_db.sql
```

Скрипт создаёт пользователя `guild_user`, базу `guild_db` и выдаёт права на схему `public`.

### Миграции и демо-данные

Миграции применяются автоматически при старте веб-приложения или CLI в режиме PostgreSQL:

* `V1__init_schema.sql` — основные таблицы: филиалы, герои, навыки, квесты, контракты, трофеи, `hero_skills`.
* `V2__seed_initial_data.sql` — начальные данные.
* `V3__auth.sql` — таблица `users` и тестовые учётные записи.
* `V4__demo_data.sql` — демонстрационные филиалы, герои, навыки, квесты, контракты и трофеи.
* `V5__demo_data_expansion.sql` — расширенный демо-набор: герои из других франшиз (Линк, Гарри Поттер, Леголас, Лара Крофт), герой без навыков, герой, готовый к повышению ранга, новые квесты и трофеи.

## Тестовые аккаунты

| Логин | Пароль | Роль | Доступ |
|---|---|---|---|
| `worker` | `worker123` | `WORKER` | `/admin` — панель работника гильдии |
| `adventurer` | `adventurer123` | `ADVENTURER` | `/cabinet` — кабинет искателя (герой Цири) |

## Сборка и запуск вручную

Собрать все модули:

```bash
mvn clean package
```

Запустить тесты:

```bash
mvn test
```

Интеграционные тесты JDBC и миграций используют отдельную схему `guild_test` в той же базе, поэтому не затрагивают рабочие данные.

### Веб-приложение

Самый быстрый способ — использовать `run.ps1` (см. раздел «Быстрый запуск»). Ниже — ручной вариант без скрипта.

1. Соберите проект — появится `guild-web/target/guild-web.war`.
2. Скопируйте WAR в каталог `webapps` установленного Tomcat 10.1:

```bash
cp guild-web/target/guild-web.war /path/to/tomcat/webapps/
```

3. Запустите Tomcat (`bin/startup.bat` в Windows или `bin/startup.sh` в Linux/macOS).
4. Откройте в браузере:

```
http://localhost:8080/guild-web/
```

Tomcat распакует WAR в `webapps/guild-web`, применит миграции и запустит приложение.

Основные адреса:

| Адрес | Назначение |
|---|---|
| `/guild-web/` | главная страница |
| `/guild-web/quests` | доска квестов, фильтр `?status=OPEN` / `IN_PROGRESS` / `COMPLETED`; кнопка «Взять квест» для искателя |
| `/guild-web/quests/take-quest` | POST-действие взятия квеста (`ADVENTURER`) |
| `/guild-web/heroes` | реестр героев с фильтрами `?q=`, `?heroClass=`, `?rank=`, `?guildId=` |
| `/guild-web/heroes/{id}` | досье героя |
| `/guild-web/guilds` | филиалы с поиском `?q=` |
| `/guild-web/guilds/{id}` | страница филиала: его герои и квесты |
| `/guild-web/login` | вход |
| `/guild-web/logout` | выход |
| `/guild-web/cabinet` | кабинет искателя (`ADVENTURER`) |
| `/guild-web/admin` | панель работника гильдии (`WORKER`) |
| `/guild-web/admin/action` | обработка POST-действий админки |

### Консольное приложение

Запустите класс `com.guild.cli.Main` из IDE или через Maven:

* по умолчанию используется PostgreSQL;
* для режима в оперативной памяти передайте аргумент `IN_MEMORY` или задайте `STORAGE_TYPE=IN_MEMORY`.

## Структура веб-модуля

```
guild-web/src/main/java/com/guild/web/
├── GuildContextListener.java      # создаёт GuildService и AuthService при старте
├── EncodingFilter.java            # UTF-8 для запросов и ответов
├── filter/AuthFilter.java         # проверка сессии и ролей для /admin и /cabinet
└── servlet/
    ├── HomeServlet.java
    ├── QuestServlet.java
    ├── HeroServlet.java
    ├── GuildServlet.java
    ├── LoginServlet.java
    ├── LogoutServlet.java
    ├── CabinetServlet.java
    ├── TakeQuestServlet.java
    ├── AdminServlet.java
    └── AdminActionServlet.java

guild-web/src/main/webapp/
├── index.jsp
├── WEB-INF/web.xml
├── WEB-INF/views/                 # JSP-представления
└── static/css, static/img         # стили и визуальные ассеты
```

## Технологии

* Java 17, Maven
* PostgreSQL, JDBC, собственный `MigrationRunner`
* Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0
* Apache Tomcat 10.1
* Docker / Docker Compose (для контейнерного запуска)
* JUnit 5
