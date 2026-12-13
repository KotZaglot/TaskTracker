# StudyFlow

Персональный трекер учебных задач. Студент записывает задание, видит ближайшие сроки, исправляет дату и отмечает сдачу. Планируемый стек — Java 21, Spring Boot, PostgreSQL, Swagger UI и Docker Compose.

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

Для расчётов нужен Python 3.9+. Команды выполняются из корня проекта. Используются скрипты курса и [данные StudyFlow](docs/01-planning/data).

```sh
python scripts/release_planner.py docs/01-planning/data/backlog.csv -W 8
python scripts/pert_cpm.py docs/01-planning/data/tasks.csv --mermaid
python scripts/pert_cpm.py docs/01-planning/data/solo.csv --deadline 8
python scripts/monte_carlo.py --history 1 2 3 4 --backlog 4 --runs 10000 --seed 42
```

Приложение и запуск через Docker Compose запланированы на ЛР2.
