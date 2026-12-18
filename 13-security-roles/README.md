# 13-security-roles

Spring Boot 3.5 / Java 21 quickstart: roles and authorities with HTTP Basic.

- Roles ADMIN, MANAGER, USER stored in SQLite (`data/app.db`, created on first run, seeded users)
- URL rules (`authorizeHttpRequests`)
- `@EnableMethodSecurity(securedEnabled = true)` with `@PreAuthorize` and `@Secured`
- `RoleHierarchy` bean: ADMIN > MANAGER > USER
- Custom JSON 401 (`AuthenticationEntryPoint`) and 403 (`AccessDeniedHandler`)

## Run

    gradle bootRun

## Users

| user    | password   | role    |
|---------|------------|---------|
| admin   | admin123   | ADMIN   |
| manager | manager123 | MANAGER |
| user    | user123    | USER    |

## Endpoints

| endpoint | rule |
|----------|------|
| GET /api/public | permitAll |
| GET /api/user/hello | URL: USER |
| GET /api/manager/hello | URL: MANAGER |
| GET /api/admin/hello | URL: ADMIN |
| GET /api/reports | `@PreAuthorize("hasRole('MANAGER')")` |
| DELETE /api/reports/{id} | `@Secured("ROLE_ADMIN")` |
| GET /api/profile/{name} | `@PreAuthorize("#name == authentication.name or hasRole('ADMIN')")` |

## curl

    curl localhost:8080/api/public
    curl localhost:8080/api/user/hello                      # 401 JSON
    curl -u user:user123 localhost:8080/api/user/hello      # 200
    curl -u user:user123 localhost:8080/api/manager/hello   # 403 JSON
    curl -u manager:manager123 localhost:8080/api/user/hello  # 200 (hierarchy)
    curl -u manager:manager123 localhost:8080/api/reports   # 200
    curl -u manager:manager123 -X DELETE localhost:8080/api/reports/1  # 403
    curl -u admin:admin123 -X DELETE localhost:8080/api/reports/1      # 200
    curl -u user:user123 localhost:8080/api/profile/admin   # 403
    curl -u admin:admin123 localhost:8080/api/profile/user  # 200

See `requests.http` for the same calls.
