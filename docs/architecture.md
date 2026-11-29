# Архітектура Niffler NG

Схема: `niffler-diagram.png` у корені репозиторію.

## Сервіси та взаємодія

```
 Browser ──► frontend (niffler-ng-client / niffler-ng-gql-client, :3000 local / :80 docker)
               │  OAuth 2.0 Authorization Code + PKCE
               ├────────────► niffler-auth :9000 ──(Kafka topic "users")──► niffler-userdata
               │                    │ JWT (issuer)
               ▼                    ▼
           niffler-gateway :8090  (REST + GraphQL, resource server, перевіряє JWT від auth)
               │ gRPC ─────────► niffler-currency :8092 (gRPC) / :8091 (HTTP)
               │ gRPC|REST|SOAP ► niffler-userdata :8088 (gRPC) / :8089 (REST + SOAP /ws)
               │ REST ─────────► niffler-spend :8093 ──gRPC──► niffler-currency
               ▼
          PostgreSQL :5432 — окрема БД на сервіс: niffler-auth, niffler-userdata, niffler-spend, niffler-currency
```

| Сервіс | Роль | API | БД |
|---|---|---|---|
| niffler-auth | Spring Authorization Server: логін, реєстрація, видача токенів (OIDC). Після реєстрації шле `UserJson` у Kafka topic `users` | Web-форми `/login`, `/register`, OAuth endpoints `/oauth2/*` | `niffler-auth` (users, authorities) |
| niffler-userdata | Профіль, валюта, друзі/інвайти. `@KafkaListener(topics="users", groupId="userdata")` створює запис користувача | REST, SOAP (`/ws/userdata.wsdl`, XSD `userdata.xsd`), gRPC (`niffler-userdata.proto`) | `niffler-userdata` (user, friendship) |
| niffler-spend | Витрати й категорії, статистика | REST | `niffler-spend` (spend, category) |
| niffler-currency | Курси валют, конвертація | gRPC `GetAllCurrencies`, `CalculateRate` | `niffler-currency` |
| niffler-gateway | Єдина точка для фронта: REST (`/api/*`, а також `/api/v2`, `/api/v3` з пагінацією, Swagger `/swagger-ui/index.html`) та GraphQL (`/graphql`, `/graphiql`). Протокол до userdata — `niffler-userdata.client: grpc|rest|soap` | REST, GraphQL | — |
| niffler-grpc-common | `.proto` файли і згенерований код | — | — |

## Профілі Spring

У кожному `application.yaml`: `local` (localhost), `docker` (хости `*.niffler.dc`, `niffler-all-db`, `kafka:9092`),
`prod`/`staging` (зовнішні адреси `*.niffler.qa.guru`), у деяких сервісів `application-test.yaml` для unit-тестів.

## Docker-оточення (docker-compose.yml)

- Контейнери: `niffler-all-db` (postgres 15.1, `max_prepared_transactions=100`, init-скрипт `postgres/script`
  створює БД зі списку `CREATE_DATABASES`), `zookeeper`, `kafka`, `auth/currency/gateway/spend/userdata.niffler.dc`,
  `frontend.niffler.dc`.
- Профіль `test`: `selenoid` (+ `selenoid/browsers.json`, chrome 145), `selenoid-ui` (:9091), `niffler-e-2-e`
  (образ з `niffler-e-2-e-tests/Dockerfile`, запуск `gradle test -Dtest.env=docker`), `allure` (:5050), `allure-ui` (:5252).
- Образи сервісів збираються Jib (`jibDockerBuild` / `jib`), префікс `IMAGE_PREFIX` з `docker.properties`.
- Логи сервісів монтуються в `./logs/<service>/app.log` — їх читає `AllureBackendLogsExtension`.
- Мережа `niffler-network`; Selenoid під’єднує браузери до `niffler-ng-10_niffler-network`.

## Моки (docker-compose.mock.yml + wiremock/)

- `currency.niffler.dc` → `adven27/grpc-wiremock`: gRPC-стаби `wiremock/grpc/mappings/{getAllCurrencies,calculateRate}.json`,
  proto з `niffler-grpc-common/src/main/proto`, порт Wiremock 8888, gRPC 8092.
- `userdata.niffler.dc` → `wiremock/wiremock:2.35.0` на 8089, REST-стаб `wiremock/rest/mappings/currentUser.json`
  (response templating, CORS).
- Тестів, які використовують ці моки, у e2e-модулі ще немає (див. course-map, урок 20).

## Потік реєстрації та логіну (важливо для тестів)

1. Фронт → auth `/register` (форма з CSRF `XSRF-TOKEN`) → auth зберігає користувача → Kafka `users` → userdata створює профіль.
   Тобто профіль у userdata з’являється **асинхронно**.
2. Логін: `/oauth2/authorize` (code_challenge PKCE) → форма `/login` → redirect з `code` → `/oauth2/token`
   (code_verifier) → `id_token` → фронт кладе токен і ходить у gateway з `Authorization: Bearer`.
   У тестах це відтворює `AuthApiClient` + `OAuthUtils` + `ThreadSafeCookieStore`/`CodeInterceptor`.
