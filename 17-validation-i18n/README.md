# 17-validation-i18n

Spring Boot 3.5 quickstart: Bean Validation, custom constraint (`@StrongPassword`), validation groups (`Create` / `Update`),
i18n messages (`messages.properties`, `messages_ru.properties`, `Accept-Language`) and RFC 9457 `ProblemDetail` errors.
DB: SQLite (`data/app.db`).

## Run

    gradle bootRun

(Needs Java 21; no wrapper included.) Test: `gradle test`.

## Try

Valid:

    curl -X POST localhost:8080/users -H "Content-Type: application/json" -d "{\"name\":\"Ann\",\"email\":\"ann@example.com\",\"age\":30,\"password\":\"Secret123\"}"

Invalid, Russian messages:

    curl -X POST localhost:8080/users -H "Content-Type: application/json" -H "Accept-Language: ru" -d "{\"email\":\"bad\",\"age\":10,\"password\":\"weak\"}"

Response (`application/problem+json`): `title`, `detail`, `status`, and an `errors[]` array of `{field, message}`.

Update group (name/password not required, but present values are validated):

    curl -X PUT localhost:8080/users/1 -H "Content-Type: application/json" -H "Accept-Language: ru" -d "{\"age\":12}"

More in `requests.http`.
