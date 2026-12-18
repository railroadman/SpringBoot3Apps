# 10-websocket-raw

Raw Spring WebSocket (`TextWebSocketHandler`) chat: session registry, broadcast,
handshake interceptor (requires `?name=`), HTML client, message log in SQLite (`data/app.db`).

## Run

    gradle bootRun

## Try

1. Open http://localhost:8080/ in two tabs, use different names, press Connect, send messages.
2. Handshake without `name` is rejected with 400: `ws://localhost:8080/ws`.
3. View the persisted log: http://localhost:8080/api/log
