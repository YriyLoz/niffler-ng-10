# e2e-фреймворк (`niffler-e-2-e-tests`)

Увесь код у `src/test/java/guru/qa/niffler`. Модуль не має `src/main`.

## Структура пакетів

| Пакет | Що всередині |
|---|---|
| `config` | `Config` (інтерфейс + `getInstance()`), `LocalConfig`, `DockerConfig` — URL сервісів, JDBC, gRPC-адреси, папка скриншотів, Allure Docker API |
| `jupiter/annotation` | Анотації тестових даних: `@User`, `@Category`, `@Spending`, `@ApiLogin`, `@Token`, `@ScreenShotTest`, `@DisabledByIssue` |
| `jupiter/annotation/meta` | Мета-анотації класів: `@WebTest`, `@RestTest`, `@GqlTest`, `@GrpcTest`, `@SoapTest` |
| `jupiter/extension` | JUnit 5 extensions (нижче) |
| `api` | Retrofit-інтерфейси: `AuthApi`, `GatewayApi`, `GatewayV2Api`, `SpendApi`, `UserdataApi`, `UserdataSoapApi`, `GhApi`, `AllureDockerApi`; `api/core` — `ThreadSafeCookieStore`, `CodeInterceptor`, SOAP-конвертери |
| `service` | `RestClient` (база для Retrofit-клієнтів), `UsersClient`, `SpendClient`; `service/impl` — `*ApiClient`, `*DbClient`, `UserdataSoapClient`, `GhApiClient`, `AllureDockerApiClient` |
| `data` | `entity` (auth/spend/userdata), `dao` + `impl` (Jdbc, SpringJdbc), `repository` + `impl` (Jdbc, SpringJdbc, Hibernate), `mapper`/`extractor` (RowMapper/ResultSetExtractor), `jdbc` (`DataSources`, `Connections`, `JdbcConnectionHolder(s)`), `jpa` (`EntityManagers`, `ThreadSafeEntityManager`), `tpl` (`JdbcTransactionTemplate`, `XaTransactionTemplate`), `logging` (p6spy → Allure) |
| `page`, `page/component` | Page Objects (`BasePage`, `LoginPage`, `MainPage`, `ProfilePage`, `FriendsPage`, `PeoplePage`, `RegisterPage`, `EditSpendingPage`) і компоненти (`Header`, `SpendingTable`, `StatComponent`, `Calendar`, `SearchField`, `SelectField`) |
| `condition` | Кастомні Selenide conditions: `SpendConditions`, `StatConditions`, `ScreenshotConditions`, `Color` |
| `model` | DTO-records (`UserJson`, `SpendJson`, `CategoryJson`, ...), `TestData`, `model/allure`, `model/page/RestResponsePage` |
| `utils` | `RandomDataUtils`, `OAuthUtils` (PKCE), `DateUtils`, `GrpcConsoleInterceptor`, `ScreenDiffResult` |
| `test/*` | Тести: `web`, `rest`, `gql`, `grpc`, `soap`, `fake` (навчальні `JdbcTest`, `OAuthTest`) |

Згенерований код (не редагувати): Apollo GraphQL → `build/generated/source/apollo/niffler` (пакет `guru.qa`,
запити в `src/test/graphql/*.graphql`, схема `schema.graphqls`), JAXB з WSDL → `build/generated-sources/test/xjc`
(пакет `guru.qa.jaxb.userdata`), gRPC stubs — з модуля `niffler-grpc-common`.

## Extensions

Підключаються автоматично (ServiceLoader, `META-INF/services/org.junit.jupiter.api.extension.Extension`):

| Extension | Що робить |
|---|---|
| `CookieExtension` | Чистить `ThreadSafeCookieStore` після тесту |
| `DatabasesExtension` (`SuiteExtension`) | `afterSuite`: закриває всі JDBC-з’єднання та EntityManagerFactory |
| `TestMethodContextExtension` | Кладе `ExtensionContext` поточного тесту в ThreadLocal (`context()`) — для доступу зі static-коду |
| `AllureBackendLogsExtension` (`SuiteExtension`) | Після сюїти прикладає логи сервісів (`./logs/*/app.log`) до Allure |
| `AllureDockerExtension` (`SuiteExtension`) | Тільки при `test.env=docker`: відправляє результати в allure-docker-service і генерує звіт |

Через мета-анотації:

| Мета-анотація | Extensions |
|---|---|
| `@WebTest` | `BrowserExtension`, `AllureJunit5`, `UserExtension`, `CategoryExtension`, `SpendingExtension`, `ApiLoginExtension` |
| `@RestTest`, `@GqlTest`, `@GrpcTest`, `@SoapTest` | `AllureJunit5`, `UserExtension`, `CategoryExtension`, `SpendingExtension` |

Інші: `UsersQueueExtension` (черги статичних користувачів, `@UserType StaticUser`, урок 3.2),
`IssueExtension` (`ExecutionCondition` — вимикає тест, якщо GitHub issue з `@DisabledByIssue` відкрите; потрібен
`GITHUB_TOKEN`), `ScreenShotTestExtension` (`@ScreenShotTest("img/...png")` → параметр `BufferedImage expected`,
diff прикладається в Allure; `rewriteExpected=true` перезаписує еталон), `TruncatedDatabasesExtension`
(TRUNCATE БД до класу і після кожного тесту, разом з `@Isolated`), `SpendClientInjector` (інжект `SpendClient` у поле).

### Порядок і дані в `@User`

`UserExtension` (beforeEach) створює користувача через `UsersClient` (DB або API за `client.impl`),
додає друзів/інвайти/«інших» (`friends`, `incomeInvitations`, `outcomeInvitations`, `others`), кладе `UserJson` у
Store під `NAMESPACE` і резолвить параметр `UserJson`. `CategoryExtension`/`SpendingExtension` читають
`@User.categories/spendings` і досоздають дані для того ж користувача. `ApiLoginExtension` (`@ApiLogin`) логіниться
через OAuth API, підкладає токен у LocalStorage/куки браузера і відкриває `MainPage`; токен доступний як `@Token String`.
Якщо в `@ApiLogin` задані `username/password`, логін іде під цим наявним користувачем, і тоді `@User` на методі ставити не можна (буде `IllegalStateException`).

## Приклад тесту

```java
@WebTest
class SpendingTest {
  @Test
  @User(spendings = @Spending(category = "Обучение", description = "Advanced", amount = 79990))
  @ApiLogin
  void spendingShouldBeEditable() {
    new MainPage().getSpendingTable()
        .editSpending("Advanced")
        .setNewSpendingDescription("NG")
        .saveSpending();
    new MainPage().getSpendingTable().checkTableContains("NG");
  }
}
```

## Транзакції та DB-клієнти

- `UsersDbClient` створює користувача одночасно в `niffler-auth` і `niffler-userdata` в одній XA-транзакції
  (`XaTransactionTemplate`, Atomikos). Тому Postgres має `max_prepared_transactions>0`.
- JNDI для Hibernate — simple-jndi (`jndi.properties`), DataSource-и реєструються в `DataSources`.
- Реалізацію репозиторію обирає `-Drepository.impl=jdbc|spring-jdbc|jpa`.
- SQL логуються через p6spy (`spy.properties` → `AllureAppender`) як html-вкладення за шаблоном `tpl/sql-attachment.ftl`.

## Паралелізація

`junit-platform.properties`: parallel enabled, `concurrent` для методів і класів, fixed 4 потоки, порядок класів
`@Order`. Звідси: ThreadLocal/ThreadSafe-обгортки (`ThreadSafeCookieStore`, `ThreadSafeEntityManager`,
`JdbcConnectionHolders`), унікальні випадкові користувачі на кожен тест, `@Isolated` для тестів на «всіх користувачів».

## Що ще не реалізовано

- Тести з Wiremock (є лише залежність `org.wiremock:wiremock`, стаби в `/wiremock`, `docker-compose.mock.yml`).
- Kafka consumer у тестах (є лише `kafka-clients`).
- CI/CD (`.github/workflows` відсутній).
