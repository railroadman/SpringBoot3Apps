# 08-transactions

Spring Boot 3.5 quickstart: `@Transactional` with a bank-transfer demo (Spring Data JPA + SQLite, file `data/app.db`).

## Run

    gradle bootRun

App on http://localhost:8080. Seed accounts: alice=100, bob=50. Delete `data/app.db*` to reset.
Samples: `requests.http`. Transaction logs: TRACE on `TransactionInterceptor`.

## Endpoints and what they show

| Call | Shows |
|---|---|
| `POST /api/transfer?from&to&amount&fail=true` | RuntimeException -> rollback of debit+credit |
| `POST /api/transfer/checked?...&rollbackFor=false` | Checked exception does NOT roll back by default (commit!) |
| `POST /api/transfer/checked?...&rollbackFor=true` | `rollbackFor` fixes it |
| `POST /api/transfer/audited?mode=requires-new` | REQUIRES_NEW audit survives outer rollback |
| `POST /api/transfer/audited?mode=required` | REQUIRED audit joins the tx, rolled back too |
| `POST /api/transfer/audited?mode=self` | Self-invocation: `this.method()` bypasses the proxy, REQUIRES_NEW ignored, audit lost |
| `GET /api/accounts`, `GET /api/audit` | Inspect state |

curl:

    curl -X POST "localhost:8080/api/transfer?from=alice&to=bob&amount=10&fail=true"
    curl -X POST "localhost:8080/api/transfer/audited?from=alice&to=bob&amount=10&mode=requires-new"
    curl localhost:8080/api/accounts
    curl localhost:8080/api/audit

## Notes

**Propagation**
- `REQUIRED` (default): join existing tx or start one.
- `REQUIRES_NEW`: suspend current tx, run in a new one on a new connection; commits/rolls back independently.
- `NESTED`: savepoint inside the current tx; inner failure rolls back only to the savepoint (JpaTransactionManager supports it via JDBC savepoints; not demoed here).
- Others: `SUPPORTS`, `NOT_SUPPORTED`, `MANDATORY`, `NEVER`.

**Rollback rules**: only `RuntimeException` and `Error` roll back by default; checked exceptions need `rollbackFor`. Catching the exception inside the method also prevents rollback.

**Self-invocation pitfall**: `@Transactional` works via proxy; a call from within the same bean skips it. Fix: move the method to another bean (as `AuditService`), or inject self.

**Isolation**: `@Transactional(isolation=...)` is passed to the JDBC connection.

## SQLite limitations

- Only SERIALIZABLE (and READ_UNCOMMITTED with shared cache) are supported; `READ_COMMITTED`/`REPEATABLE_READ` fail with an SQLException. Isolation levels cannot be meaningfully demoed.
- One writer at a time. With REQUIRES_NEW the inner tx uses a second connection, so it can deadlock/`SQLITE_BUSY` if the outer tx already wrote. Hence WAL + `busy_timeout` in the URL, and the audit is written **before** the outer tx touches data.
- In WAL mode, an outer tx that has read, then sees another connection commit, fails with `SQLITE_BUSY_SNAPSHOT` on its next write. Same reason for audit-first ordering.
- Locks are DB-wide, no row locks (`SELECT ... FOR UPDATE`/pessimistic locking not available).
