# 15 - OAuth2 Resource Server with self-issued JWT

Single app is both token issuer and resource server.

- RSA keypair generated at startup (tokens invalid after restart)
- `POST /token` checks user/password (SQLite, BCrypt) and issues RS256 JWT via Nimbus `JwtEncoder`, claim `scope`
- `JwtDecoder` validates tokens; `JwtAuthenticationConverter` maps `scope` -> `SCOPE_*` authorities
- `@PreAuthorize("hasAuthority('SCOPE_read')")` on endpoints
- Users in `data/app.db`, seeded: `alice/alice123` (read write), `bob/bob123` (read)

## Run

    gradle bootRun

## Try

    curl -s -X POST localhost:8080/token -H "Content-Type: application/json" -d "{\"username\":\"alice\",\"password\":\"alice123\"}"
    curl localhost:8080/me -H "Authorization: Bearer <token>"
    curl localhost:8080/items -H "Authorization: Bearer <token>"
    curl -X POST localhost:8080/items -H "Authorization: Bearer <token>"

Bob's token: GET /items -> 200, POST /items -> 403. No token -> 401.
