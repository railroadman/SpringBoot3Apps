# 14-security-oauth2-login

Spring Boot 3.5 OAuth2 client login (GitHub + Google). A custom `OAuth2UserService` maps the provider user to a `users` row in SQLite (`data/app.db`); the home page shows the stored user.

## Register an OAuth app
Redirect URI for both: `http://localhost:8080/login/oauth2/code/{registrationId}`

- GitHub: Settings > Developer settings > OAuth Apps > New. Callback: `http://localhost:8080/login/oauth2/code/github`.
- Google: Cloud Console > APIs & Services > Credentials > OAuth client ID (Web). Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`.

## Env vars
`GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`, `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` (dummy defaults let the app start; real login needs real values).

## Run
```
gradle bootRun
```
Open http://localhost:8080 and pick a provider.

Note: Google uses scopes `profile,email` (no `openid`) so the plain OAuth2 user service is used instead of the OIDC one.