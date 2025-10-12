# Управление Docker-окружением Rangiffler

Скрипт **`docker-compose-script.sh`** управляет окружением проекта **Rangiffler** через **Docker Compose**: сборка, запуск разных профилей, загрузка/выгрузка образов.

> ⚠️ Все команды ниже выполняются из **корня репозитория**.

---

## Содержание

- [Требования](#требования)
- [Быстрый старт](#быстрый-старт)
- [Команды скрипта](#команды-скрипта)
  - [`build`](#build)
  - [`start <profile>`](#start-profile)
  - [`push`](#push)
  - [`pull`](#pull)
  - [`stop`](#stop)
  - [`rm`](#rm)
- [Профили запуска](#профили-запуска)
  - [Профиль `local`](#профиль-local)
  - [Профиль `local-all`](#профиль-local-all)
  - [Профиль `docker` + параметры для e2e](#профиль-docker--параметры-для-e2e)
- [Доступные теги](#доступные-теги)

---

## Требования

- **Docker** и **Docker Compose v2**
- Для локальной сборки вне Docker:
  - **Java 21+**
  - **npm 9+** (для сборки фронтенда)

---

## Быстрый старт

```bash
# Полная сборка бэкенда и фронтенда (контейнеры не стартуют)
./docker-compose-script.sh build
# Или скачать все необходимые образы
./docker-compose-script.sh pull

# Запуск всего окружения в Docker с e2e: теги WEB, браузер firefox (теги и браузер указывать не обязательно)
./docker-compose-script.sh start docker includeTags=WEB browser=firefox
```

---

## Команды скрипта

### `build`
- Останавливает и удаляет текущие контейнеры проекта (если запущены).
- Удаляет образы `rangiffler*` (если существуют).
- Собирает **backend**.
- Собирает **frontend**.

Пример:
```bash
./docker-compose-script.sh build
```

> Контейнеры **не** стартуют автоматически.

---

### `start <profile>`
Запускает окружение по профилю: `local | local-all | docker`.

Пример:
```bash
./docker-compose-script.sh start docker includeTags=WEB,GRPC browser=firefox
```

Параметры `includeTags` и `browser` **парсятся только для профиля `docker`** и прокидываются в тестовый контейнер.

Подробнее см. раздел [Профили запуска](#профили-запуска).

---

### `push`
Пушит все образы `rangiffler*` в ваш реестр (префикс берётся из `docker.properties` → `IMAGE_PREFIX`).

```bash
./docker-compose-script.sh push
```

---

### `pull`
Пуллит необходимые образы из `docker-compose.yml` с подстановкой `${PREFIX}` и браузеры для Selenoid.

```bash
./docker-compose-script.sh pull
```

---

### `stop`
Останавливает и удаляет все контейнеры проекта.

```bash
./docker-compose-script.sh stop
```

---

### `rm`
Удаляет все контейнеры из `docker-compose.yml` и удаляет образы `rangiffler*`.

```bash
./docker-compose-script.sh rm
```

---

## Профили запуска

### Профиль `local`

```bash
./docker-compose-script.sh start local
```

В Docker поднимаются базовые зависимости:
- `zookeeper`, `kafka`, `postgres`.

Далее локально запускаем сервисы:

Бэкенд:
```bash
./gradlew bootRun --parallel --args='--spring.profiles.active=local'
```

Фронтенд:
```bash
cd rangiffler-gql-client
npm install     # при первом запуске
npm run dev
```

Тесты — вручную или командой:
```bash
./gradlew :rangiffler-e-2-e-tests:test -DincludeTags=WEB,GRPC -Dbrowser=firefox
```

---

### Профиль `local-all`

```bash
./docker-compose-script.sh start local-all
```

В Docker поднимается всё окружение **кроме e2e тестов**:
- `postgres`, `zookeeper`, `kafka`
- все backend-сервисы
- frontend
- `selenoid`, `selenoid-ui`
- `allure-docker-service`, `allure-docker-service-ui`

Для корректной маршрутизации добавьте в `hosts`:
```
127.0.0.1 frontend.rangiffler.dc
127.0.0.1 auth.rangiffler.dc
127.0.0.1 gateway.rangiffler.dc
```

Запуск e2e из корня:
```bash
# пример: WEB-тесты для окружения local-all на Firefox
./gradlew :rangiffler-e-2-e-tests:test -DincludeTags=WEB -DtestEnv=local-all -Dbrowser=firefox
```

---

### Профиль `docker` + параметры для e2e

```bash
./docker-compose-script.sh start docker includeTags='WEB,Profile' browser=firefox
```

В Docker поднимается всё, **включая e2e**:
- `postgres`, `zookeeper`, `kafka`
- все backend-сервисы
- `frontend`
- `selenoid`, `selenoid-ui`
- `allure-docker-service`, `allure-docker-service-ui`
- контейнер с тестами `rangiffler-e-2-e`

Скрипт поддерживает **два параметра** для e2e (только в профиле `docker`):
- `includeTags=<список>` — список тегов через запятую (логика **ИЛИ**).
- `browser=<chrome|firefox>` — браузер для e2e.

Эти значения экспортируются как `INCLUDE_TAGS` и `BROWSER` и добавляются к команде Gradle тестового контейнера (через `command:` в Compose).

Примеры:
```bash
# ИЛИ (WEB или GRPC), браузер Firefox
./docker-compose-script.sh start docker includeTags=WEB,GRPC browser=firefox

# Только браузер, без фильтра тегов
./docker-compose-script.sh start docker browser=chrome
```
---
### Доступные теги

> При работе с тегами можно использовать [JUnit tag-expressions](https://junit.org/junit5/docs/current/user-guide/#running-tests-tag-expressions)

Теги по фичам:
- People
- Profile
- Travel
- Login

Теги по сервисам:
- Country_service
- Photo_service
- Userdata_service

Теги по уровню/интерфейсу:
- GRPC
- WEB
- GraphQL
