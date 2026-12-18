# 11-security-basic

Spring Security quickstart: HTTP Basic + form login, `SecurityFilterChain` bean,
users in SQLite (JPA `UserDetailsService`, BCrypt), register endpoint, public vs protected URLs.

## Endpoints

| URL | Access |
|-----|--------|
| `GET /public/hello` | public |
| `POST /register` | public (JSON `username`, `password`) |
| `GET /api/me` | authenticated (Basic or form login) |
| `/admin/**` | role ADMIN (registered users get USER -> 403) |
| `/login` | default Spring form login page |

## Run

```
gradle bootRun
```

DB file is created at `data/app.db` (ddl-auto=update). CSRF is disabled for simplicity (quickstart only).

## curl

```
curl http://localhost:8080/public/hello
curl -X POST http://localhost:8080/register -H "Content-Type: application/json" -d "{\"username\":\"alice\",\"password\":\"secret123\"}"
curl -i http://localhost:8080/api/me
curl -u alice:secret123 http://localhost:8080/api/me
curl -i -u alice:wrong http://localhost:8080/api/me
curl -i -u alice:secret123 http://localhost:8080/admin/x
```

Form login: open http://localhost:8080/api/me in a browser, you are redirected to `/login`.
