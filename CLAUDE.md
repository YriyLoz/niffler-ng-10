# CLAUDE.md — Niffler NG (QA.GURU Advanced, потік 10)

Навчальний проєкт курсу QA.GURU Advanced. Мікросервісний застосунок обліку витрат **Niffler** + модуль автотестів
`niffler-e-2-e-tests`. Основна робота студента — в e2e-модулі; сервіси здебільшого взяті з референс-репозиторію курсу.

Детальніше: [docs/architecture.md](docs/architecture.md), [docs/e2e-framework.md](docs/e2e-framework.md),
[docs/course-map.md](docs/course-map.md) (уроки курсу → код).

## Стек

Java 21 (Gradle toolchain), Gradle wrapper, Spring Boot, PostgreSQL 15.1, Kafka 7.3.2 (+ Zookeeper), gRPC, GraphQL,
SOAP, React/Vite фронтенд. Тести: JUnit 5, Selenide 7, Allure, Retrofit/OkHttp, Apollo (GraphQL), JDBC / Spring-JDBC /
Hibernate 7 + Atomikos (XA), p6spy, Wiremock, Lombok.

## Модулі (settings.gradle)

| Модуль | Призначення | Порти (local) |
|---|---|---|
| `niffler-auth` | Spring Authorization Server, OAuth 2.0 + OIDC (PKCE), реєстрація; Kafka producer (topic `users`) | 9000 |
| `niffler-gateway` | API-шлюз для фронта: REST (+Swagger) і GraphQL; ходить у userdata/currency/spend | 8090 |
| `niffler-userdata` | Профілі, друзі, інвайти; REST + SOAP (`/ws/userdata.wsdl`) + gRPC; Kafka consumer | 8089 (HTTP/SOAP), 8088 (gRPC) |
| `niffler-spend` | Витрати й категорії, REST | 8093 |
| `niffler-currency` | Курси валют, gRPC (без web-стартера: HTTP-порт 8091 є в конфігу, але не відкривається) | 8092 (gRPC) |
| `niffler-grpc-common` | `.proto` + згенеровані stubs (використовують сервіси та тести) | — |
| `niffler-e-2-e-tests` | Автотести (тільки `src/test`) | — |
| `niffler-ng-client` / `niffler-ng-gql-client` | Фронт REST / GraphQL (npm, не входять у Gradle) | 3000 |

Інфраструктура: Postgres 5432 (`postgres`/`secret`, БД `niffler-auth`, `niffler-currency`, `niffler-spend`,
`niffler-userdata`), Kafka 9092, Zookeeper 2181. У Docker-профілі `test`: Selenoid 4444, Selenoid UI 9091,
Allure 5050, Allure UI 5252. Frontend у докері — порт 80 (`frontend.niffler.dc`).

## Запуск

### Локально одною командою (`run-local.sh`)
```bash
bash run-local.sh            # docker: postgres/zookeeper/kafka → bootJar → auth → currency/userdata/spend/gateway → фронт (npm run dev)
bash run-local.sh gql        # те саме з niffler-ng-gql-client
bash run-local.sh status     # UP/DOWN сервісів і контейнерів
bash run-local.sh stop       # зупинити сервіси й фронт, запущені скриптом (stop-all — ще й контейнери)
SKIP_BUILD=true bash run-local.sh   # без перезбірки; SKIP_FRONT=true — без фронта
```
- Не видаляє чужі контейнери (на відміну від `localenv.sh`): стартує наявні `niffler-all`/`zookeeper`/`kafka` або створює їх.
- Сервіси — `java -jar` найсвіжішого jar з `build/libs` з `--spring.profiles.active=local`; логи `.local-run/logs/`, PID-и
  `.local-run/pids/` (обидва в `.gitignore`, як і `logs/`, куди пишуть самі сервіси).
- Готовність — по TCP-порту (IPv4 і IPv6: vite на macOS слухає лише `::1`); currency перевіряється по gRPC 8092.
- Без `GOOGLE_APPLICATION_CREDENTIALS` userdata стартує з `--firebase.enabled=false --firebase.path=` (`NoopMessagingService`).
- При падінні сервісу виводить хвіст його логу й зупиняється (фронт тоді не стартує). Перевірено на macOS користувачем.

### Локально (IDE)
```bash
bash localenv.sh                # УВАГА: зупиняє і видаляє ВСІ docker-контейнери, потім піднімає postgres, zookeeper, kafka
cd niffler-ng-client && npm i && npm run build:dev   # фронт на http://localhost:3000 (або npm run dev)
cd niffler-auth && ../gradlew bootRun --args='--spring.profiles.active=local'   # auth першим
# далі в будь-якому порядку з профілем local: niffler-currency, niffler-spend, niffler-gateway, niffler-userdata
bash ports.sh                   # вбити процеси на 9000 8092 8090 8093 8089 3000
```
У IDEA для кожного `Niffler*Application` вказати Active profiles: `local`.

### Docker
```bash
bash docker-compose-dev.sh        # jibDockerBuild усіх сервісів + docker compose up (без тестів)
bash docker-compose-dev.sh push   # те саме + push образів у Docker Hub
bash docker-compose-e2e.sh        # сервіси + тести в контейнері + selenoid + allure (COMPOSE_PROFILES=test)
docker compose -f docker-compose.mock.yml up -d   # Wiremock замість currency (gRPC) і userdata (REST)
```
Для docker-режиму потрібен `/etc/hosts`: `127.0.0.1 frontend.niffler.dc auth.niffler.dc gateway.niffler.dc` (див. README).
Свій префікс образів: `docker.properties` (`IMAGE_PREFIX`) + `build.gradle` (`dockerHubName`).

### Тести
```bash
./gradlew :niffler-e-2-e-tests:test                                   # усі, local-конфіг
./gradlew :niffler-e-2-e-tests:test --tests 'guru.qa.niffler.test.web.*'
./gradlew :niffler-e-2-e-tests:test --tests '*SpendingTest' -Dclient.impl=api -Drepository.impl=jdbc
```
Allure: `./gradlew :niffler-e-2-e-tests:allureServe` (плагін `io.qameta.allure`).

### -D перемикачі (усі System properties прокидаються в test JVM)
| Властивість | Значення | Де читається | Ефект |
|---|---|---|---|
| `test.env` | `docker` / (нічого) | `Config.getInstance()`, `BrowserExtension`, `AllureDockerExtension`, build.gradle | `DockerConfig` (хости `*.niffler.dc`, remote Selenoid) або `LocalConfig` (localhost) |
| `client.impl` | `api` / (нічого = db) | `UsersClient`, `SpendClient` | Як extensions створюють тестові дані: через API або напряму в БД |
| `repository.impl` | `jpa` (default) / `jdbc` / `spring-jdbc` | `*Repository.getInstance()` | Реалізація репозиторіїв для DB-клієнтів |
| `user.timezone` | напр. `UTC`, `Europe/Moscow` | JVM | Таймзона (важливо для дат витрат) |

Env-змінні: `ALLURE_DOCKER_API`, `HEAD_COMMIT_MESSAGE`, `BUILD_URL`, `EXECUTION_TYPE` (AllureDockerExtension),
`GITHUB_TOKEN` (GhApiClient → IssueExtension / `@DisabledByIssue`).

## Підводні камені (gotchas)

- `niffler-userdata` у профілі `local` має `firebase.enabled: true` і `path: ${GOOGLE_APPLICATION_CREDENTIALS}` —
  без цієї env-змінної падає з `Could not resolve placeholder 'GOOGLE_APPLICATION_CREDENTIALS'`
  (`PropertiesLogger` резолвить усі властивості). Обхід: `--firebase.enabled=false --firebase.path=`.
- `niffler-currency` не відкриває HTTP-порт 8091 (немає web-стартера) — перевіряти треба gRPC 8092.
- **Компіляція тестів потребує запущеного gateway.** `test` залежить від `generateNifflerApolloSources` →
  `downloadNifflerApolloSchemaFromIntrospection` з `http://localhost:8090/graphql` (у docker — `gateway.niffler.dc`).
  Без gateway тести не зберуться. Також xjc генерує SOAP-класи з `userdata.wsdl` (див. `userdataWsdlUrl`).
- `localenv.sh` і `docker-compose-*.sh` роблять `docker stop/rm $(docker ps -a -q)` — **видаляють усі контейнери**
  на машині, а compose-скрипти ще й `docker rmi` образів `niffler*`.
- `Dockerfile` тестів запускає з `-Drepository=jpa`, але код читає `repository.impl` — властивість ігнорується
  (працює лише тому, що default теж `jpa`).
- Мережа Selenoid захардкоджена: `-container-network niffler-ng-10_niffler-network` — залежить від імені папки
  проєкту (compose project name). Якщо папка називається інакше, браузери не побачать сервіси.
- `docker-compose-selenoid.yml` має `platform: linux/arm64` (Apple Silicon); в основному compose — `linux/${ARCH}`.
- README каже Selenoid UI на 9090, насправді в compose — **9091**.
- `Config.projectId = "niffler-ng-10"`, а в README URL Allure з `projects/niffler-ng` — звіряйте при пошуку звіту.
- Тести паралельні: `junit-platform.properties` → concurrent, fixed parallelism 4. Тести, що чіпають глобальний стан
  (напр. «всі користувачі»), ізольовані через `@Isolated` + `TruncatedDatabasesExtension` (TRUNCATE усіх БД).
- Postgres запускається з `max_prepared_transactions=100` — потрібно для XA (Atomikos). Без цього XA-транзакції падають.
- Базові extensions підключаються **автоматично** через ServiceLoader:
  `src/test/resources/META-INF/services/org.junit.jupiter.api.extension.Extension`
  (Cookie, Databases, TestMethodContext, AllureBackendLogs, AllureDocker).
- Gateway ходить у userdata через протокол з `niffler-userdata.client` в application.yaml (`rest` / `soap` / `grpc`, зараз `grpc`).
- Скриншот-тести: еталони в `src/test/resources/screenshots/local|selenoid/` — різні для локального Chrome і Selenoid.

## Конвенції коду (e2e)

- Пакет `guru.qa.niffler`; тести в `test/{web,rest,gql,grpc,soap,fake}`; класи `*Test`.
- Клас тесту позначається мета-анотацією: `@WebTest`, `@RestTest`, `@GqlTest`, `@GrpcTest`, `@SoapTest`.
- Тестові дані — декларативно через анотації: `@User(categories=..., spendings=..., friends=N, incomeInvitations=N, ...)`,
  логін через API — `@ApiLogin` (+ `@Token String token` параметр). Користувач інжектиться параметром `UserJson`.
- Page Object: `page/*Page` extends `BasePage`, компоненти в `page/component` extends `BaseComponent`; методи
  повертають `this` або наступну сторінку (fluent), перевірки — методи `check*`. Кастомні Selenide-умови в `condition/`.
- Клієнти: інтерфейси `service/*Client` з `getInstance()`, реалізації в `service/impl` (`*ApiClient`, `*DbClient`);
  HTTP через Retrofit-інтерфейси в `api/` і базовий `RestClient`.
- DB-шар: `data/entity` → `dao` (+`impl` Jdbc/SpringJdbc) → `repository` (+`impl` Jdbc/SpringJdbc/Hibernate);
  транзакції через `JdbcTransactionTemplate` / `XaTransactionTemplate`.
- `@ParametersAreNonnullByDefault` на класах, `@Nonnull`/`@Nullable` на методах; моделі — Java records (`*Json`).
- Allure: `@Step` / `Allure.step`, вкладення HTTP і SQL через шаблони `src/test/resources/tpl/*.ftl`.
- Випадкові дані — `utils/RandomDataUtils` (javafaker).

## Робочі правила для Claude

- Користувач пише українською/російською — відповідати українською.
- Не комітити й не пушити без явного прохання; перед зміною коду чи конфігів — спитати.
- Не запускати `localenv.sh` / `docker-compose-*.sh` без попередження (видаляють контейнери).
