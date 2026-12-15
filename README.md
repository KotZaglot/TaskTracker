# TaskTracker

В TaskTracker можно записать задание, найти его по названию, изменить срок, отметить сдачу или удалить дубль. В списке можно выбрать предмет и статус. Ближайшие дедлайны идут первыми.

Стек — Java 21, Spring Boot, PostgreSQL 17 и Docker. Для запуска выполните `docker compose up --build` и откройте [Swagger](http://localhost:8080/docs).

## Как проверить CI/CD

[Изменения №38](https://github.com/KotZaglot/TaskTracker/pull/38) · [Запуски main](https://github.com/KotZaglot/TaskTracker/actions/workflows/ci.yml?query=branch%3Amain+event%3Apush) · [Файл конвейера](.github/workflows/ci.yml)

```mermaid
flowchart LR
  A[PR или push в main] --> B[verify · Maven и PostgreSQL]
  A --> C[image · сборка Docker]
  B --> D{Обе проверки прошли?}
  C --> D
  D -->|Да, PR| E[Можно слить PR]
  D -->|Да, main| F[publish · GHCR]
  D -->|Нет| G[Остановка]
```

1. В PR откройте Checks. В verify проверяются стиль, тесты, покрытие и статический анализ. Параллельно image собирает контейнер. Обе проверки обязательны для слияния.
2. В Actions откройте запуск для main. В Summary видны тесты и покрытие. Внизу в Artifacts лежит quality с отчётом JaCoCo.
3. Откройте publish. Он загружает собранный образ, отправляет его в GHCR и сверяет digest. Версия и контрольная сумма есть в Summary и release.csv. На отдельном сервере приложение не запускается.

## Объём проекта

В [бэклоге](docs/01-planning/backlog.md) 10 историй. Первые 4 вошли в MVP, ещё 3 добавлены в [PR №38](https://github.com/KotZaglot/TaskTracker/pull/38). Остались статистика, напоминания и экспорт. [Расчёт для семи историй](docs/01-planning/release-plan.md) приведён отдельно от плана MVP.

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

### Расширение после MVP · US4, US6 и US7

В текущей версии реализованы 7 из 10 историй. Три дополнения оценены отдельно в 6 SP. Исходный прогноз 6,71 ч относится только к четырём историям MVP. Локально прошли 16 тестов, в том числе 8 сценариев с PostgreSQL.

В Swagger откройте GET `/api/tasks` и нажмите **Try it out**. Любое поле можно оставить пустым.

| Параметр | Пример | Условие |
|---|---|---|
| subject | Методы оптимизации | Полное название предмета без учёта регистра |
| status | OPEN | OPEN для открытых задач, DONE для выполненных |
| q | лр2 | Подстрока названия без учёта регистра |
| limit | 10 | Ограничение количества результатов после фильтрации и сортировки |

Условия применяются вместе. До смены статуса из шага 3 попробуйте `GET /api/tasks?status=OPEN&q=лр2&limit=10`. При отсутствии совпадений сервер возвращает `200` и `[]`. Неизвестный статус даёт `400`.

Для удаления тестовой записи передайте её ID в DELETE `/api/tasks/{id}`. Запись удаляется безвозвратно. Первый ответ — `204` без тела, повторный — `404`.

Для локальной проверки исходников нужны JDK 21 и Maven 3.9. Команда `mvn checkstyle:check spotless:check test` выполняет анализ, проверку формата и тесты. Для полного прогона с PostgreSQL см. раздел ЛР3.

### Запуск тестов из IntelliJ IDEA

Рабочая папка JUnit — корень проекта. В этой локальной установке сначала запустите Docker Desktop и выполните `docker start tasktracker-ci-pg`, если контейнер остановлен. Затем запустите пакет `ru.tasktracker` в src/test/java. При отсутствии DB_URL тесты используют локальный файл `.test-db-password` с паролем без перевода строки и отдельную базу `tasktracker_test` на 127.0.0.1:15438 под пользователем postgres. Файл исключён из Git.

На другом компьютере укажите DB_URL вида `jdbc:postgresql://localhost:5432/tasktracker_test`, DB_USER и DB_PASSWORD для отдельной пустой тестовой базы. Если локальной настройки и DB_URL нет, 8 сценариев с PostgreSQL пропускаются.

## ЛР3 · Качество и производительность

[Версия lab3](https://github.com/KotZaglot/TaskTracker/tree/lab3) · [Качество и тесты](docs/03-quality/quality-report.md) · [Технический долг](docs/03-quality/tech-debt.md) · [Нагрузочный тест](docs/03-quality/performance.md) · [Журнал выпусков](docs/03-quality/releases.md)

Выполнены четыре истории MVP. Для переноса срока отправьте через Swagger PUT `/api/tasks/{id}` со всеми тремя полями из примера выше и изменённой датой. ID и статус сохранятся. Если записи нет, ответ будет 404. GET `/api/tasks?limit=50` возвращает до 50 ближайших работ. Допустимые значения limit от 1 до 200. Без него доступен полный список.

В версии lab3 было 13 тестов, включая пять сценариев с PostgreSQL. Отчёт JaCoCo и статический анализ доступны в артефакте quality. При успешной проверке main образ публикуется в GHCR. Для обычной демонстрации достаточно локального Docker Compose.
