# 19-scheduling-async-events

Spring Boot 3.5 quickstart: `@Scheduled` (fixedRate + cron), `@Async` with a custom executor,
`@EventListener`, `@TransactionalEventListener(AFTER_COMMIT)`. Results and audit go to SQLite (`data/app.db`).

## Run

    gradle bootRun

(Java 21, Gradle installed; no wrapper.) App listens on :8080.

## What happens

- `Jobs.fixedRate` every 10s and `Jobs.cron` every minute write rows to `job_result`.
- `POST /async/{name}` runs on the `jobExecutor` pool (threads `job-*`), returns immediately.
- `POST /orders` saves an order in a transaction and publishes `OrderCreated`:
  - `@EventListener` runs inside the tx -> audit `EVENT_SYNC` (rolled back with the tx on failure).
  - `@TransactionalEventListener(AFTER_COMMIT)` + `@Async` -> audit `AFTER_COMMIT` only if committed.
- With `fail=true` the tx rolls back: no order, no audit rows at all.

## curl

    curl -X POST "localhost:8080/orders?item=book"
    curl -X POST "localhost:8080/orders?item=broken&fail=true"
    curl -X POST localhost:8080/async/report1
    curl localhost:8080/results
    curl localhost:8080/audit

Note: SQLite pool size is 1 to avoid `database is locked`.
