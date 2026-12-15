# Тесты

Maven собирает [три класса JUnit](../src/test/java/ru/tasktracker) из стандартной папки Java. [Настройка PostgreSQL](../README.md) нужна для восьми сценариев TaskScenarioTest. Команда для полного прогона — `mvn verify`. В CI пропуск сценариев останавливает проверку.
