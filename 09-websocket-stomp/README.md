# 09-websocket-stomp

WebSocket + STOMP chat: SockJS endpoint `/ws`, simple in-memory broker (`/topic`),
`@MessageMapping("/chat")` handler, messages persisted in SQLite (`data/app.db`), static HTML client
(sockjs-client and stomp-websocket from webjars).

## Run
```
gradle bootRun
```
(Java 21; `data/` directory is created at first run if missing.)

## Try
1. Open http://localhost:8080 in two browser tabs, set different names, send messages.
2. Reload a tab: history is loaded from SQLite via `GET /api/messages`.
3. See `requests.http` for the history endpoint.
