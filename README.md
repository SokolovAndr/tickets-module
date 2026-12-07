# Tickets-module
Многомодульный Maven-проект для работы с билетами и перевозчиками на Spring Boot.

[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=SokolovAndr_tickets-module&metric=alert_status)](https://sonarcloud.io/dashboard?id=SokolovAndr_tickets-module)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=SokolovAndr_tickets-module&metric=coverage)](https://sonarcloud.io/dashboard?id=SokolovAndr_tickets-module)

## 📋 Описание

Проект представляет собой модульное приложение на Java 17, построенное на Maven и Spring Boot 3.2.5.  
Основная бизнес-логика — управление билетами, маршрутами и перевозчиками.
Дополнительно реализован web-модуль с HTML-формами на Spring MVC + Spring Security.

## 📸 Скриншоты

<table>
  <tr>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-01-login.png" alt="Вход"/>
      <br/><b>Вход</b>
    </td>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-02-home.png" alt="Главная"/>
      <br/><b>Главная</b>
    </td>
  </tr>
  <tr>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-03-routes-list.png" alt="Маршруты"/>
      <br/><b>Маршруты с поиском</b>
    </td>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-04-route.png" alt="Маршрут с билетами"/>
      <br/><b>Маршрут с билетами</b>
    </td>
  </tr>
  <tr>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-05-my-tickets.png" alt="Мои билеты"/>
      <br/><b>Мои билеты</b>
    </td>
    <td style="text-align: center; width: 50%;">
      <img src="docs/images/desktop-06-profile.png" alt="Профиль"/>
      <br/><b>Профиль</b>
    </td>
  </tr>
</table>

<p style="text-align: center;">
  <b>📱 Мобильная версия</b><br/>
  <img src="docs/images/mobile-01-home.png" width="180" alt="Главная страница, мобильная версия"/>
  <img src="docs/images/mobile-02-routes-list.png" width="180" alt="Список маршрутов, мобильная версия"/>
  <img src="docs/images/mobile-03-route.png" width="180" alt="Детали маршрута, мобильная версия"/>
  <img src="docs/images/mobile-04-my-tickets.png" width="180" alt="Мои билеты, мобильная версия"/>
  <img src="docs/images/mobile-05-profile.png" width="180" alt="Профиль, мобильная версия"/>
</p>

## 📦 Модули проекта

| Модуль | Назначение |
|--------|-----------|
| `tickets-module-app` | Точка входа, конфигурация, интеграционные тесты |
| `tickets-module-web` | Web-слой: HTML-формы, Spring MVC-контроллеры |
| `tickets-module-impl` | Реализация: Сервисы (Use Cases), JPA-адаптеры, UNIT тесты |
| `tickets-module-domain` | Чистые доменные модели, интерфейсы (Порты) и бизнес-исключения. Не зависит от Spring и JPA. |
| `tickets-module-api` | Контракты REST API: DTO и интерфейсы контроллеров (генерируются из OpenAPI) |
| `tickets-module-db` | Только Liquibase-миграции (XML). Java-кода нет |

### Зависимости между модулями

```mermaid
graph TD
    APP[tickets-module-app] --> WEB[tickets-module-web]
    APP --> DB[tickets-module-db]
    WEB --> IMPL[tickets-module-impl]
    WEB --> DOMAIN[tickets-module-domain]
    IMPL --> API[tickets-module-api]
    IMPL --> DOMAIN[tickets-module-domain]
```

## 🛠 Технологии

| Технология                     | Назначение                                            |
|--------------------------------|-------------------------------------------------------|
| ☕ Java 17 + Spring Boot 3.2.5  | Основной язык и фреймворк                             |
| 🔐 Spring Security 6           | Сессии, JWT                                           |
| 🖼 Thymeleaf                   | Шаблонизатор для web-форм                             |
| 📦 Maven (wrapper)             | Многомодульная сборка                                 |
| 🐘 PostgreSQL 13               | Основная база данных (через `compose.yaml`)           |
| 🧪 JUnit 5 + Mockito + MockMvc | Юнит- и интеграционные тесты                          |
| 📊 JaCoCo 0.8.11               | Покрытие кода                                         |
| 🔍 SonarCloud                  | Анализ качества и Quality Gate                        |
| 🐳 Docker Compose              | Запуск всего стека (БД + Redis + App)                 |
| 📦 Testcontainers              | Подъём PostgreSQL для интеграционных тестов           |
| 📄 OpenAPI Generator           | Генерация DTO и интерфейсов контроллеров              |
| 🏗 Dockerfile                  | Multi-stage сборка Docker-образа приложения           |
| 🔄 MapStruct 1.5.5             | Генерация мапперов Domain ↔ DTO и JPA Entity ↔ Domain |
| 🔴 Redis 7                     | Кэш купленных билетов пользователя                    |
| 📈 Prometheus                  | Сбор метрик приложения                                |
| 📊 Grafana                     | Визуализация метрик и дашборды                        |
| 📨 Apache Kafka 3.9.2 | Брокер сообщений для асинхронной передачи событий заказов |



## 🚀 Быстрый старт

### ✅ Требования

| Требование | Версия / Примечание       |
|------------|---------------------------|
| ☕ JDK | 17+                       |
| 📦 Maven | или встроенный `./mvnw`   |
| 🐳 Docker + Docker Compose | для запуска инфрастуктуры |


### 📥 Клонирование репозитория

```bash
git clone https://github.com/SokolovAndr/tickets-module.git
cd tickets-module
```


### ▶️ Запуск приложения

У вас есть **три варианта** запуска. Выбирайте тот, который удобнее для ваших задач.

#### 🐳 Вариант 1: Полный запуск через Docker Compose (Самый простой)

Этот способ поднимает **весь стек** (PostgreSQL, Redis и само Spring Boot приложение) в изолированных контейнерах. 
Вам не нужно устанавливать JDK или Maven, достаточно только Docker.

**⚠️ ВАЖНО:** Перед запуском откройте `compose.yaml` и убедитесь, что задано значение переменной `JWT_SECRET`.

1. Соберите и запустите всё одной командой:
   ```bash
   docker compose -f docker/compose.yaml up --build -d
   ```
2. Приложение будет доступно на http://localhost:8080
3. Остановить всё: docker compose -f docker/compose.yaml down

#### 💻 Вариант 2: Локальный запуск в IDEA (Для разработки)

В этом варианте Docker используется только для БД и Redis, а приложение вы запускаете в IDEA (чтобы работал Debug).
1. Поднимите только инфраструктуру (БД и Redis):
   ```bash
   docker compose -f docker/compose.yaml up -d postgres redis
   ```
2. Откройте IDEA -> Run -> Edit Configurations.
3. В поле Environment variables добавьте: `JWT_SECRET=super_secret_jwt_key_which_is_long_enough_12345`
4. Укажите профиль: local.
5. Запустите Application.java. Приложение будет доступно на http://localhost:8080.

#### 📦 Вариант 3: Запуск через JAR-файл (Ближе к Production)
1. Поднимите инфраструктуру:
   ```bash
   docker compose -f docker/compose.yaml up -d postgres redis
   ```
2. Соберите приложение:
   ```bash
   ./mvnw clean package
   ```
3. Передайте секрет и запустите JAR:

```bash
$env:JWT_SECRET="ПОДСТАВИТЬ_ЗНАЧЕНИЕ_JWT_SECRET"
java -jar tickets-module-app/target/tickets-module-app-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```
Приложение будет доступно на http://localhost:8080.

### 🔨 Для полной сборки с интеграционными тестами и агрегированным отчётом JaCoCo:

```bash
./mvnw clean verify -P aggregate-coverage
```
Агрегированный отчёт будет доступен по пути:
tickets-module-app/target/site/jacoco/index.html

## ⚙️ Конфигурация

Проект поддерживает профили Spring:

| Профиль | Назначение |
|---------|-----------|
| `application-local.yml` | Локальная конфигурация |
| `application-test.yml` | Конфигурация для интеграционных тестов (PostgreSQL в Docker через Testcontainers) |

Интеграционные тесты (`*IT`) используют `Testcontainers`. 
При запуске тестов автоматически поднимается одноразовый контейнер PostgreSQL 13, миграции Liquibase накатываются на него, а после завершения — контейнер останавливается. 
Отдельно поднимать БД через `docker compose` для тестов не нужно — достаточно, чтобы был доступен Docker.

Redis подключается в профиле `application-local.yml`. В тестах кэш отключён (`spring.cache.type: none`).

## 📨 Асинхронная обработка событий (Kafka)

При изменении статуса заказа (создание, оплата, отмена, возврат) основной сервис отправляет событие в Kafka в формате JSON в топик `order-events-topic`.

События содержат всю информацию о заказе (ID, статус, цена, даты и т.д.) и сериализуются с отключенными заголовками типов (`spring.json.add.type.headers=false`) и поддержкой дат в формате ISO-8601.

### Отправляемые события
Событие отправляется при вызове методов: `create`, `payOrder`, `cancelOrder`, `refundOrder` и в планировщике `timeOutExpired`.

### Консюмер (Отдельный микросервис)
Для чтения событий используется отдельное приложение `tickets-module-consumer`. Оно подключено к той же Kafka и БД, и читает сообщения с параметром `auto.offset.reset=earliest`.

### Просмотр сообщений
Вы можете посмотреть сообщения в топике через утилиту внутри контейнера:
```bash
docker exec -it tickets-module-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic order-events-topic \
  --from-beginning
```

## 🔐 Безопасность

В проекте используются две независимые цепочки Spring Security:

| Цепочка | Область                               | Механизм                            |
|---------|---------------------------------------|-------------------------------------|
| UI | /login, /register, статические ресурсы | Form login + HTTP-сессия            |
| REST API | /api/**                               | JWT Bearer (OAuth2 Resource Server) |

Для UI-цепочки текущий пользователь резолвится через SessionCurrentUserService, для REST — через JwtCurrentUserService.

## ⚡ Кэширование

Проект использует Redis для кэширования списка купленных билетов пользователя.

### Что кэшируется

- Метод `TicketsService.findAllMyTickets(userId)`.
- Endpoint `GET /api/tickets/my`.
- Один ключ на пользователя: `tickets:userTickets::<userId>`.

### Настройки

| Параметр | Значение |
|---|---|
| Сериализация | JSON (`GenericJackson2JsonRedisSerializer`) |
| TTL | 30 минут |
| Инвалидация | `@CacheEvict` на `buyTicket` и `returnTicket` |
| Fallback | `LoggingCacheErrorHandler` — при падении Redis метод идёт в Postgres |

### Проверка

```bash
docker exec -it tickets-module-redis redis-cli keys "tickets:*"
docker exec -it tickets-module-redis redis-cli ttl "tickets:userTickets::<userId>"
docker exec -it tickets-module-redis redis-cli get "tickets:userTickets::<userId>"

```

## 🧪 Тестирование

| Тип тестов           | Плагин   | Инфраструктура              | Расположение                                             |
|----------------------|----------|-----------------------------|----------------------------------------------------------|
| Юнит-тесты           | Surefire | без внешних зависимостей    | */src/test/java (классы *Test)                           |
| Интеграционные тесты | Failsafe | Testcontainers (PostgreSQL) | tickets-module-app/src/test/java, классы с суффиксом *IT |

### Запуск только юнит-тестов:

```bash
./mvnw test
```
### Запуск всех тестов (юнит + интеграционные):

```bash
./mvnw verify -P aggregate-coverage
```

## 📊 Покрытие кода

Проект использует агрегированный отчёт JaCoCo — отчёты со всех модулей собираются в tickets-module-app:
```bash
./mvnw clean verify -P aggregate-coverage
```
SonarCloud использует агрегированный отчёт через параметр:
`sonar.coverage.jacoco.aggregateXmlReportPaths=tickets-module-app/target/site/jacoco/jacoco.xml`

### 🛠 Почему используется профиль `aggregate-coverage`?

Плагин `jacoco-maven-plugin` (цель `report-aggregate`) собирает отчёт **только по прямым зависимостям** модуля, в котором он запускается. Так как `tickets-module-impl` для `tickets-module-app` — транзитивная зависимость (идёт через `web`), JaCoCo не видит его и не включает в отчёт.

Чтобы не нарушать архитектуру (где `app` не должен напрямую зависеть от `impl`), используется Maven-профиль `aggregate-coverage`:

- **Обычная сборка** (`./mvnw clean verify`) — зависимости остаются чистыми, архитектура не нарушается.
- **Сборка с профилем** (`./mvnw clean verify -P aggregate-coverage`) — профиль временно добавляет `impl` в зависимости `app`, чтобы JaCoCo собрал единый корректный отчёт для SonarCloud.

> 💡 Это осознанный обход ограничения JaCoCo, а не архитектурное решение. В CI (`ci.yaml`) сборка всегда запускается с этим профилем.

## 📖 Архитектурные решения

Ключевые решения зафиксированы в [ADR](docs/adr/):
- [0001 — Разбиение на Maven-модули](docs/adr/0001-multimodule-structure.md)
- [0002 — JPA-сущности как доменные модели (Устарело)](docs/adr/0002-jpa-as-domain.md)
- [0003 — Две цепочки Security: session + JWT](docs/adr/0003-jwt-and-sessions.md)
- [0004 — Redis для кэша купленных билетов](docs/adr/0004-caching-strategy.md)
- [0005 — Отклонение от правила web → impl](docs/adr/0005-web-impl-coupling.md)
- [0006 — Выделение чистого домена (Hexagonal Architecture)](docs/adr/0006-hexagonal-architecture.md)

## 👤 Автор

**SokolovAndr** — [GitHub](https://github.com/SokolovAndr)

---

> ⚠️ Проект находится в активной разработке. UI, API и структура могут меняться.
