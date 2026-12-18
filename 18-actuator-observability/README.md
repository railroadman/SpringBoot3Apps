# 18-actuator-observability

Spring Boot 3.5 + Actuator quickstart: custom Micrometer Counter/Timer, custom `HealthIndicator` (SQLite), `InfoContributor`, logging with MDC request id, runtime log level change.

Stack: Java 21, Gradle (Groovy), SQLite (`data/app.db`, Hibernate `SQLiteDialect`, `ddl-auto=update`).

## Run

    gradle bootRun

(Run from this folder; `data/` must exist - it is included.)

## Try

    curl -i -X POST localhost:8080/notes -H "Content-Type: application/json" -H "X-Request-Id: demo-123" -d "{\"text\":\"hello\"}"
    curl localhost:8080/notes
    curl localhost:8080/actuator/health
    curl localhost:8080/actuator/info
    curl localhost:8080/actuator/metrics/notes.created
    curl localhost:8080/actuator/metrics/notes.list.time
    curl localhost:8080/actuator/metrics/http.server.requests
    curl -X POST localhost:8080/actuator/loggers/demo -H "Content-Type: application/json" -d "{\"configuredLevel\":\"TRACE\"}"

Console log lines carry the request id: `[demo-123]`. The response echoes `X-Request-Id`.

## Where things are

- `NoteController` - `notes.created` Counter, `notes.list.time` Timer
- `SqliteHealthIndicator` - `components.sqlite` in `/actuator/health`
- `BuildInfoContributor` - `runtime` in `/actuator/info`
- `RequestIdFilter` - MDC `requestId`, referenced in `logging.pattern.console`
- Structured JSON logs: uncomment `logging.structured.format.console=ecs` in `application.properties` (Boot 3.4+)
