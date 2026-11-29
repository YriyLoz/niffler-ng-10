# Уроки курсу → коміти еталону (main)

Джерело: `git log --first-parent main` (60 комітів, усі від автора курсу, PR у `qa-guru`).
**Merge** — коміт злиття PR на main (стан проєкту *після* уроку). **Зміни** — коміт з гілки PR з самим кодом уроку.
Обсяг — `git diff --shortstat <merge>^1 <merge>`.

> Нумерація автора в назвах гілок трохи інша, ніж у програмі курсу: гілки `17.1-docker` і `hw-17.2` — це уроки
> **19.1–19.2** (Docker), а `hw-13.2-16.2` — домашки до 13.2–16.2. Уроки 8.x, 10.2, 12.x, 13.1, 15.1, 16.1
> не мають окремих комітів (теорія, або код сервісів був у проєкті з першого коміту).

## Таблиця

| # | Урок курсу | Merge на main | Зміни (коміт уроку) | PR / гілка | Що додано | Обсяг |
|---|---|---|---|---|---|---|
| 1 | 1. Niffler і його тестування Advanced | `d13149c` | `d13149c` | — (стартовий коміт) | Увесь проєкт: сервіси, фронти, перший тест і перший extension (Spring-JDBC), реєстрація через API | 614 файлів |
| 2 | 2. Знайомство з Niffler NG, локальний запуск | `93a73a7` | `93a73a7` | — (прямий коміт) | Фікс firebase для gql-client і userdata, API-реалізація `SpendClient` | 9 ф., +897/−27 |
| 3 | 3.1 Вступ до JUnit Extensions | `23b474a` | `4b3f756` | #1 `3.1-extensions` | `BrowserExtension`, інтерфейс `SuiteExtension`, розділення `SpendingExtension` | 8 ф., +161/−21 |
| 4 | 3.2 JUnit Extensions: інтерфейси | `e067d96` | `57c205f` | #3 `3.2-extensions` | `IssueExtension`, `UsersQueueExtension` | 10 ф., +225/−28 |
| 5 | 3.3 Мета-анотації, способи підключення | `d9f1d87` | `f1e4534` | #6 `3.3-extensions` | `TestMethodContextExtension`, мета-анотації | 6 ф., +55/−11 |
| 6 | ДЗ 3.1–3.3 | `9b7d303` | `5cfbe31` | #10 `hw-3.1-3.3` | `CategoryExtension`, покращений `UsersQueueExtension`, Page Objects, web-тести, `@User`, `RandomDataUtils` | 29 ф., +890/−120 |
| 7 | 4.1 JDBC: основи | `d7d5781` | `7968079` | #11 `4.1-jdbc` | DAO-інтерфейси, Entity, `SpendDbClient` | 14 ф., +328/−147 |
| 8 | 4.2 JDBC транзакції, JTA | `1a8aafe` | `17cc195` | #12 `4.2-jdbc-jta` | Atomikos, `DatabasesExtension`, транзакційні методи | 8 ф., +294/−92 |
| 9 | ДЗ 4.1–4.2 | `3a4347c` | `b37b9f3` | #16 `hw-4.1-4.2` | Auth і Userdata DAO, `UsersDbClient` з XA | 16 ф., +444/−3 |
| 10 | 5.1 Spring-JDBC: основи | `39ca73c` | `6df6d2c` | #17 `5.1-spring-jdbc` | RowMappers, DAO на Spring-JDBC | 8 ф., +275/−1 |
| 11 | 5.2 Spring-JDBC транзакції | `1f3f742` | `2a5129b` | #18 `5.2-spring-jdbc-jta` | `TransactionTemplate`, спільне рішення для XA, рефакторинг | 20 ф., +377/−363 |
| 12 | ДЗ 5.1–5.2 | `12b2804` | `b243c82` | #20 `hw-5.1-5.2` | `findAll()` у DAO, RowMappers для Category/Authority, обробка `EmptyResultDataAccessException` | 18 ф., +450/−25 |
| 13 | 6.1 Специфікація JPA | `dfa5f53` | `f653153` | #21 `6.1-hibernate` | JPA-Entity, концепція Repository | 16 ф., +518/−25 |
| 14 | 6.2 Hibernate + JNDI + JTA | `73ac699` | `b3b149f` | #22 `6.2-hibernate-jta` | Hibernate-репозиторії, Simple-JNDI, persistence | 14 ф., +671/−47 |
| 15 | 6.3 Repository в Extension (+ДЗ 6.1–6.2) | `c8faac1` | `5ed4b9a` | #23 `6.3-dbextensions-hw-6.1-6.2` | `UserExtension`: створення юзера, друзі, інвайти | 65 ф., +1631/−291 |
| 16 | 7.1 Фреймворк з нуля | `9729841` | `9dc94ea` | #25 `7.1-framework` | `@Nullable`/`@Nonnull` анотації | 63 ф., +482/−26 |
| 17 | 7.2 Базові класи, DI | `fb9fcaf` | `3956d32` | #26 `7.2-framework-di` | Абстрактний `RestClient`, `ThreadSafeCookieStore`, `BasePage`, фабричні методи | 25 ф., +349/−67 |
| 18 | ДЗ 6.3–7.2 | `172302c` | `2d9f5b3` | #30 `hw-6.3-7.2` | Повні API- і DB-клієнти, більше тестів, `@User`, чисті репозиторії | 76 ф., +2813/−568 |
| — | 8.1–8.2 Паралелізація JUnit 5 | ❌ окремого коміту немає | — | — | `junit-platform.properties` і ThreadSafe-обгортки з’являються в комітах 7.2 і ДЗ | — |
| 19 | 9.1 Allure Lifecycle, логи сервісів | `813b45e` | `dfe8410` | #31 `9.1-allure-lifecycle` | Логи сервісів у звіт, перший скриншот-тест | 11 ф., +243/−1 |
| 20 | 9.2 Кастомні вкладення (SQL) | `953b66b` | `7753645` | #32 `9.2-allure-sql` | Шаблон SQL-вкладень | 6 ф., +82/−3 |
| 21 | ДЗ 9.1–9.2 | `b2c412f` | `e822df2` | #33 `hw-9.1-9.2` | Збір усіх логів, перезапис еталонних скринів, покращення `SpendingExtension` | 25 ф., +404/−42 |
| 22 | 10.1 Selenide Conditions | `82af30e` | `d353022` | #34 `10.1-selenide-conditions` | Кастомні Selenide conditions | 6 ф., +136/−19 |
| — | 10.2 Нестатична конфігурація Selenide | ❌ | — | — | — | — |
| — | 11.1 OAuth 2.0 + OIDC, PKCE | ❌ (теорія) | — | — | — | — |
| 23 | 11.2 OAuth через Retrofit + Extension | `2ddbe05` | `17b6643` | #35 `11.2-oauth` | OAuth 2.0 логін через API | 16 ф., +313/−21 |
| 24 | 11.3 Розширення покриття | `39a1d6c` | `87011d6` | #36 `11.3-rest-tests` | e2e REST-тести | 13 ф., +303/−13 |
| 25 | ДЗ 10.1–11.3 | `266cabd` | `266cabd` | — (прямий коміт) | Conditions, API-тести друзів/людей/інвайтів, перехід на `@ApiLogin`, `TruncatedDatabasesExtension` | 36 ф., +1525/−439 |
| — | 12.1–12.2 Spring Boot REST, винятки | ❌ | — | — | Код сервісів є з першого коміту | — |
| — | 13.1 GraphQL у Spring Boot | ❌ | — | — | Gateway GraphQL є з першого коміту | — |
| 26 | 13.2 GraphQL-тести з Apollo | `35cb7b3` | `2effa43`, `d76064d` | #42 `13.2-graphql` | GraphQL-тест для gateway (два коміти в PR) | 17 ф., +859/−6 |
| — | 14 Установче заняття з диплому | ❌ | — | — | — | — |
| — | 15.1 gRPC у Spring Boot | ❌ | — | — | Сервіси з gRPC є з першого коміту | — |
| 27 | 15.2 gRPC-тести | `65017ed` | `0fe0d2f` | #43 `15.2-grpc` | gRPC-тест для niffler-currency | 9 ф., +423/−282 |
| — | 16.1 SOAP у Spring Boot | ❌ | — | — | — | — |
| 28 | 16.2 SOAP-тести через Retrofit | `710050a` | `6ddc49e` | #44 `16.2-soap` | SOAP-тест для userdata, пакет `guru.qa.jaxb.userdata` | 22 ф., +325/−52 |
| 29 | ДЗ 13.2–16.2 | `e6d6e82` | `40a1a7e` | #45 `hw-13.2-16.2` | gRPC API Userdata + тести, SOAP-тести, GraphQL-тести | 55 ф., +2519/−271 |
| — | 17 Unit-тести | ❌ | — | — | — | — |
| — | 18.1–18.6 iOS / XCUITests | ❌ | — | — | Не стосується репо | — |
| 30 | 19.1–19.2 Docker-compose, докеризація | `0e3150c` | `fc89b55` | #46 `17.1-docker` | Тести в docker-оточенні, Selenoid для macOS, базовий образ gradle для тестів | 36 ф., +220/−120 |
| 31 | ДЗ 19.x (у автора «17.2») | `1ec10fc` | `bd2115c` | #47 `hw-17.2` | `AllureDockerExtension` | 13 ф., +242/−9 |
| — | 20.1–20.2 Wiremock | ❌ ще немає | — | — | — | — |
| — | 21.1–21.3 Kafka | ❌ ще немає | — | — | — | — |
| — | 22 Конференції | — | — | — | — | — |
| — | 23 CI/CD | ❌ ще немає | — | — | — | — |
| — | 24 Q&A диплом | ❌ | — | — | — | — |

## Як користуватись

```bash
git switch -c my-course d13149c          # своя гілка від стартового коміту (main не чіпати)
# ... пишете ДЗ до уроку, комітите ...
git merge 23b474a                        # підтягнути еталон уроку 3.1 (merge-коміт = весь PR)
# або тільки коміт уроку:
git cherry-pick 4b3f756
# для merge-коміту через cherry-pick потрібно: git cherry-pick -m 1 23b474a
git diff HEAD 23b474a                     # порівняти свій стан з еталоном після уроку
```

`git merge <merge>` найзручніший: він тягне весь PR, а наступні merge лягають без повторних конфліктів.
CLAUDE.md і docs/ збережіть окремо (їх немає в історії main), наприклад закомітьте першим комітом у своїй гілці.
