# 16-security-method-acl

Method-level authorization with a custom `PermissionEvaluator` (`hasPermission`) and owner-based access to documents.
Users and documents live in SQLite (`data/app.db`), HTTP Basic auth.

- `@PostFilter("hasPermission(filterObject,'read')")` - list only readable docs
- `@PostAuthorize("hasPermission(returnObject,'read')")` - get one doc
- `@PreAuthorize("hasPermission(#id,'Document','write')")` - update/delete
- Rules (`DocumentPermissionEvaluator`): read = owner, ADMIN, or doc is `shared`; write = owner or ADMIN.

Seeded users (password `pass`): alice, bob (USER), admin (ADMIN). Docs: 1 alice private, 2 alice shared, 3 bob private.

## Run

    gradle bootRun

(Java 21; no wrapper included.) Tests: `gradle test`.

## curl

    curl -u alice:pass localhost:8080/documents
    curl -u bob:pass   localhost:8080/documents/1          # 403
    curl -u bob:pass   localhost:8080/documents/2          # 200 (shared)
    curl -u bob:pass -X PUT -H "Content-Type: application/json" -d '{"title":"x","content":"y"}' localhost:8080/documents/2   # 403
    curl -u alice:pass -X POST -H "Content-Type: application/json" -d '{"title":"n","content":"c","shared":false}' localhost:8080/documents
    curl -u admin:pass localhost:8080/documents/3          # 200
    curl -u alice:pass -X DELETE localhost:8080/documents/3   # 403

More in `requests.http`.
