# 12-security-jwt

Stateless JWT auth with Spring Boot 3.5, Spring Security, jjwt 0.13, SQLite and BCrypt.

- `POST /auth/register` - create user (BCrypt hash stored in SQLite `data/app.db`)
- `POST /auth/login` - returns `accessToken` (15 min) + `refreshToken` (7 days)
- `POST /auth/refresh` - exchange a refresh token for a new pair
- `GET /api/me` - protected; requires `Authorization: Bearer <accessToken>`
- `JwtAuthFilter` (`OncePerRequestFilter`) validates the access token on each request; refresh tokens are rejected there (`typ` claim).
- Secret: `app.jwt.secret` property (env `JWT_SECRET`), at least 32 chars.

## Run

```
gradle bootRun
```

## curl

```
curl -X POST localhost:8080/auth/register -H "Content-Type: application/json" -d '{"username":"alice","password":"secret123"}'
curl -X POST localhost:8080/auth/login -H "Content-Type: application/json" -d '{"username":"alice","password":"secret123"}'
curl localhost:8080/api/me -H "Authorization: Bearer <accessToken>"
curl -X POST localhost:8080/auth/refresh -H "Content-Type: application/json" -d '{"refreshToken":"<refreshToken>"}'
```

Note: refresh tokens are not stored or revoked (kept minimal); add a token table for rotation/revocation.
