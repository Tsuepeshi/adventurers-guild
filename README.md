# Adventurers Guild (Гильдия искателей приключений)

Многомодульный Java-проект (Этап 1: Core, SOLID, InMemory, CLI).

## Структура
- `guild-core` — доменная модель (6 сущностей + связь M:N), интерфейсы репозиториев, InMemory-реализации на `LinkedHashMap`, бизнес-логика в `GuildService` и `ApplicationFactory`.
- `guild-cli` — консольный интерфейс на паттернах `Command` и `CommandFactory`.

## Запуск
1. Откройте корневой `pom.xml` в IntelliJ IDEA (как Maven-проект).
2. Запустите `com.guild.cli.Main`.
