# TaskTracker

Персональный трекер учебных задач. Студент записывает задание, видит ближайшие сроки, исправляет дату и отмечает сдачу. Стек — Java 21, Spring Boot, PostgreSQL, Swagger UI и Docker Compose.

## ЛР1 · Планирование

[Доска Kanban](https://github.com/users/KotZaglot/projects/1/views/1) · [Задачи](https://github.com/KotZaglot/TaskTracker/issues) · [Версия lab1](https://github.com/KotZaglot/TaskTracker/tree/lab1)

| Раздел | Материалы |
|---|---|
| 1.1 | [Видение продукта](docs/01-planning/vision.md) |
| 1.2 | [Карта](docs/01-planning/story-map.md) · [10 историй](docs/01-planning/backlog.md) |
| 1.3 | [Оценки PERT](docs/01-planning/estimates.md) |
| 1.4 | [WSJF и состав MVP](docs/01-planning/prioritization.md) |
| 1.5 | [График и прогноз](docs/01-planning/release-plan.md) |
| 1.6 | [Доска и правила](docs/01-planning/process.md) · [Рабочее соглашение](docs/01-planning/team-agreement.md) |

## Как повторить расчёты

Для расчётов нужен Python 3.9+. Команды выполняются из корня проекта. Используются скрипты курса и [данные TaskTracker](docs/01-planning/data).

```sh
python scripts/release_planner.py docs/01-planning/data/backlog.csv -W 8
python scripts/pert_cpm.py docs/01-planning/data/tasks.csv --mermaid
python scripts/pert_cpm.py docs/01-planning/data/solo.csv --deadline 8
python scripts/monte_carlo.py --history 1 2 3 4 --backlog 4 --runs 10000 --seed 42
```

## ЛР2 · Запуск приложения

Из корня проекта при запущенном Docker Desktop выполните `docker compose up`. Для пересборки после изменения кода используйте `docker compose up --build`. Отдельная установка JDK и PostgreSQL для запуска в контейнерах не требуется.

- [Swagger UI](http://localhost:8080/docs) · [Состояние сервиса](http://localhost:8080/actuator/health) · [Список задач](http://localhost:8080/api/tasks)
- [Ветки и ревью](docs/02-pipeline/branching.md) · [Измерения CI](docs/02-pipeline/ci-optimization.md) · [GitHub Actions](https://github.com/KotZaglot/TaskTracker/actions) · [Версия lab2](https://github.com/KotZaglot/TaskTracker/tree/lab2)

Сервис доступен только на локальном интерфейсе. Если порт занят, задайте `APP_PORT` в локальном файле `.env`. Пароль по умолчанию предназначен для локальной разработки. Свой `DB_PASSWORD` задайте до первого запуска. PostgreSQL хранит данные в томе pgdata. Для остановки с сохранением данных используйте `docker compose down`.

### PostgreSQL для локальной разработки

Запуск только базы — `docker compose up -d db`. В IntelliJ IDEA или DataGrip укажите `localhost:15432`, базу и пользователя `tasktracker`. Внутри Docker адрес базы — `db:5432`. Локальный том — `tasktracker_pgdata`. Для запуска Java вне Docker задайте DB_PASSWORD из локальной конфигурации.

### Демонстрация через Swagger

1. Выполните POST `/api/tasks` с примером ниже. Ответ 201 содержит ID и статус OPEN.
2. Откройте GET `/api/tasks`. Ближайшая дата идёт первой.
3. Выполните PATCH `/api/tasks/{id}/status` с полученным ID и телом `{"completed":true}`. Вернуть задачу в работу можно значением false.

```json
{
  "title": "Защитить ЛР2",
  "subject": "Методы оптимизации",
  "dueDate": "2026-12-14"
}
```

Для локальной проверки исходников нужны JDK 21 и Maven 3.9. Команда `mvn checkstyle:check spotless:check test` выполняет анализ, проверку формата и тесты. Для полного прогона с PostgreSQL см. раздел ЛР3.

## ЛР3 · Качество и производительность

[Версия lab3](https://github.com/KotZaglot/TaskTracker/tree/lab3) · [Качество и тесты](docs/03-quality/quality-report.md) · [Технический долг](docs/03-quality/tech-debt.md) · [Нагрузочный тест](docs/03-quality/performance.md) · [Журнал выпусков](docs/03-quality/releases.md)

Выполнены четыре истории MVP. Для переноса срока отправьте через Swagger PUT `/api/tasks/{id}` со всеми тремя полями из примера выше и изменённой датой. ID и статус сохранятся. Если записи нет, ответ будет 404. GET `/api/tasks?limit=50` возвращает до 50 ближайших работ. Допустимые значения limit от 1 до 200. Без него доступен полный список.

В CI запускаются 13 тестов, включая пять сценариев с настоящей PostgreSQL. Отчёт JaCoCo и статический анализ доступны в артефакте quality. При успешной проверке main образ публикуется в GHCR. Для обычной демонстрации достаточно локального Docker Compose.
