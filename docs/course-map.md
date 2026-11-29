# Карта курсу QA.GURU Advanced → код

Статус станом на 2026-11-29. Код у `main` — копія референс-репозиторію курсу (коміти `qa-guru`, PR #1–#47).
Шляхи e2e відносно `niffler-e-2-e-tests/src/test/java/guru/qa/niffler/`.

Легенда: ✅ є в коді · ⚠️ частково (є залежності/інфраструктура, немає тестів) · ❌ немає · — теоретичний урок / не про код репо.

| Урок | Тема | Статус | Де в коді |
|---|---|---|---|
| 1 | Niffler і його тестування Advanced | — | README.md, `niffler-diagram.png` |
| 2 | Знайомство з Niffler NG, локальний запуск | ✅ | `localenv.sh`, `ports.sh`, README «Запуск локально», профілі `local` в `application.yaml` |
| 3.1 | Вступ до JUnit Extensions, callbacks, життєвий цикл | ✅ | `jupiter/extension/BrowserExtension`, `SuiteExtension`, `SpendingExtension` |
| 3.2 | JUnit Extensions: інтерфейси | ✅ | `IssueExtension` (`ExecutionCondition`), `UsersQueueExtension` (`ParameterResolver`), `@DisabledByIssue` |
| 3.3 | Мета-анотації, 3 способи підключення | ✅ | `jupiter/annotation/meta/*`, `META-INF/services/org.junit.jupiter.api.extension.Extension`, `TestMethodContextExtension`, `@RegisterExtension` |
| 4.1 | JDBC: основи | ✅ | `data/dao` + `impl/*Jdbc`, `data/entity`, `data/jdbc/Connections`, `DataSources`, `SpendDbClient` |
| 4.2 | JDBC транзакції, JTA, межі транзакцій | ✅ | `data/tpl/JdbcTransactionTemplate`, `XaTransactionTemplate` (Atomikos), `DatabasesExtension`, `UsersDbClient` |
| 5.1 | Spring-JDBC: основи | ✅ | `data/dao/impl/*SpringJdbc`, `data/mapper/*RowMapper`, `data/extractor/*` |
| 5.2 | Spring-JDBC транзакції | ✅ | `TransactionTemplate` + XA у `data/tpl`, `*SpringJdbc` репозиторії |
| 6.1 | Специфікація JPA | ✅ | `data/entity/**` (JPA-анотації), `data/repository/*` |
| 6.2 | Hibernate + JNDI + JTA | ✅ | `data/repository/impl/*Hibernate`, `data/jpa/EntityManagers`, `ThreadSafeEntityManager`, `jndi.properties` (simple-jndi) |
| 6.3 | Repository в Extension | ✅ | `UserExtension` (`@User` friends/invitations), `UsersClient`/`SpendClient` через репозиторії, `-Drepository.impl` |
| 7.1 | Мінімалістичний фреймворк з нуля | ✅ | `@Nonnull/@Nullable`, `@ParametersAreNonnullByDefault` по всьому коду |
| 7.2 | Базові класи, DI | ✅ | `service/RestClient`, `api/core/ThreadSafeCookieStore`, `page/BasePage`, `page/component/BaseComponent`, `SpendClientInjector` |
| 8.1–8.2 | Паралелізація JUnit 5 | ✅ | `src/test/resources/junit-platform.properties`, `@Isolated` + `TruncatedDatabasesExtension`, ThreadLocal-обгортки |
| 9.1 | Allure Lifecycle, логи сервісів у звіті | ✅ | `AllureBackendLogsExtension`, перший скриншот-тест, `ScreenShotTestExtension` |
| 9.2 | Кастомні html-вкладення (SQL) | ✅ | `data/logging/AllureAppender`, `SqlAttachmentData`, `spy.properties`, `tpl/sql-attachment.ftl` |
| 10.1 | Selenide Conditions | ✅ | `condition/SpendConditions`, `StatConditions`, `ScreenshotConditions`, `Color` |
| 10.2 | Нестатична конфігурація Selenide, selenide-core | ⚠️ | Використовується статичний `Configuration` у `BrowserExtension`; нестатичного `SelenideDriver` у коді немає |
| 10.3 | Q&A Allure і Selenide | — | — |
| 11.1 | OAuth 2.0 + OIDC, PKCE | ✅ | `utils/OAuthUtils`, `test/fake/OAuthTest` |
| 11.2 | OAuth через Retrofit + JUnit Extension | ✅ | `api/AuthApi`, `service/impl/AuthApiClient`, `api/core/CodeInterceptor`, `ApiLoginExtension`, `@ApiLogin`, `@Token` |
| 11.3 | Розширення покриття | ✅ | `test/rest/*` (Friends, Invitations, Registration, UsersV2, FriendsV2), `GatewayApiClient`, `GatewayV2ApiClient` |
| 12.1–12.2 | Spring Boot REST сервіс, винятки | ✅ (сервіси) | `niffler-*` сервіси, `@ControllerAdvice`/exception handlers у сервісах |
| 13.1 | GraphQL у Spring Boot | ✅ (сервіс) | `niffler-gateway/.../controller/graphql` |
| 13.2 | GraphQL автотести з Apollo | ✅ | `test/gql/*`, `src/test/graphql/*.graphql`, Apollo-плагін у `build.gradle` |
| 14 | Установче заняття з диплому | ❌ | Дипломного проєкту ще немає |
| 15.1 | gRPC у Spring Boot | ✅ (сервіс) | `niffler-grpc-common/src/main/proto`, gRPC-сервери в currency/userdata |
| 15.2 | gRPC автотести | ✅ | `test/grpc/*`, `BaseGrpcTest`, `utils/GrpcConsoleInterceptor`, `allure-grpc` |
| 16.1 | SOAP у Spring Boot | ✅ (сервіс) | `niffler-userdata` (`userdata.xsd`, `/ws`) |
| 16.2 | SOAP тести через Retrofit | ✅ | `test/soap/*`, `api/UserdataSoapApi`, `api/core/converter/Soap*`, xjc з WSDL |
| 16.3 | Q&A GraphQL, gRPC, SOAP | — | — |
| 17 | Unit-тести | ✅ (сервіси) | `src/test` у сервісах, `application-test.yaml` (H2, Mockito) |
| 18.1–18.6 | iOS / XCUITests | ❌ | Не стосується цього репо |
| 19.1 | Docker-compose: ізольований запуск тестів | ✅ | `docker-compose.yml` (профіль `test`), `docker-compose-e2e.sh`, `niffler-e-2-e-tests/Dockerfile`, `DockerConfig`, Selenoid |
| 19.2 | Докеризація Niffler | ✅ | Jib у `build.gradle` сервісів, `docker-compose-dev.sh`, `docker.properties`; hw 17.2 — `AllureDockerExtension` |
| 19.3 | Q&A Docker-compose | — | — |
| 20.1 | Wiremock in-memory REST | ⚠️ | Є лише залежність `org.wiremock:wiremock`; тестів немає |
| 20.2 | Wiremock standalone REST/gRPC | ⚠️ | `docker-compose.mock.yml`, `wiremock/grpc/mappings/*`, `wiremock/rest/mappings/currentUser.json`; тестів немає |
| 21.1 | Kafka producer/consumer у Spring Boot | ✅ (сервіс) | auth → topic `users` (`NifflerAuthProducerConfiguration`), userdata `@KafkaListener` |
| 21.2 | Kafka consumer у тестах | ⚠️ | Є лише `kafka-clients`; consumer/тестів немає |
| 21.3 | Q&A Wiremock і Kafka | — | — |
| 22 | Конференції | — | — |
| 23 | CI/CD pipeline | ❌ | `.github/workflows` немає (є лише `ISSUE_TEMPLATE`); env `HEAD_COMMIT_MESSAGE`/`BUILD_URL`/`EXECUTION_TYPE` уже читає `AllureDockerExtension` |
| 24 | Q&A диплом | ❌ | — |

## Наступні кроки (за курсом)

1. Wiremock: тест у `test/` з in-memory `WireMockServer` / `@WireMockTest`, потім тести проти `docker-compose.mock.yml`.
2. Kafka: `KafkaService`/extension з `KafkaConsumer` на topic `users`, тест «реєстрація → повідомлення в Kafka».
3. CI/CD: GitHub Actions workflow, що запускає `docker-compose-e2e.sh` і публікує Allure.
4. Диплом.
