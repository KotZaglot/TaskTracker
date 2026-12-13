# ЛР3 · Выпуск Docker-образов

Выбран вариант без отдельного стенда. После push в main [CI](../../.github/workflows/ci.yml) проверяет код и собирает образ. Задание publish получает право packages:write только на этапе публикации. Для PR оно пропускается. Отдельный сервер не используется.

Реестр — `ghcr.io/kotzaglot/tasktracker`. Версия состоит из номера workflow и первых 12 символов SHA. После отправки workflow сверяет digest с реестром и записывает версию, digest, полный коммит и ID запуска в release.csv. Результат доступен в Summary и артефакте release. Для новых выпусков см. [журнал main](https://github.com/KotZaglot/TaskTracker/actions/workflows/ci.yml?query=branch%3Amain+event%3Apush). Для метрик учитывать только успешный publish, по одному событию на версию.

| Запуск | Тег в реестре | Digest, подтверждённый в GHCR |
|---|---|---|
| [№42](https://github.com/KotZaglot/TaskTracker/actions/runs/49152490035) | build-42-eae4e9e48e15 | `sha256:57a070644e561b311ceab971815ab8dbf3ea427fc50e8368e7e2eaccff37e522` |
| [№44](https://github.com/KotZaglot/TaskTracker/actions/runs/49152878709) | build-44-1c0ab18981c7 | `sha256:de0127dca98cca18d0caf2268e7bc975eb63a1b53c6b8669deb659aa800d4330` |

При выпуске №42 задание публикации собирало образ повторно. Во время работы над CI Maven Central возвращал HTTP 429. Начиная с №44 образ передаётся между заданиями в архиве со сроком хранения один день. Это исключает вторую сборку при публикации. Первая сборка всё ещё зависит от доступности внешних репозиториев.

Для проверки конкретной версии с доступом на чтение пакета выполните `docker buildx imagetools inspect ghcr.io/kotzaglot/tasktracker:build-44-1c0ab18981c7` и сопоставьте digest с таблицей.
