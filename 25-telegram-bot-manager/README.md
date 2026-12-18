# Telegram Bot Manager

Spring Boot 3.5 / Java 21 service that manages Telegram bots and channels, publishes news to channels and collects statistics. Telegram Bot API is called over HTTP with Spring `RestClient` (no bot library). Storage is SQLite (`data/app.db`).

## Important facts

- **A bot cannot create a channel via the Bot API.** A human creates the channel and adds the bot as an administrator (with "Post messages" right). The service then **registers** the channel (numeric chat id or `@username`) and verifies it with `getChat` + `getChatMember`. Registration is rejected if the bot is not an admin.
- The API base URL is configurable (`telegram.api-base`, env `TELEGRAM_API_BASE`, default `https://api.telegram.org`) so it can point to a mock.
- Bot tokens are stored in the DB but masked in all API responses.

## Problems solved

- One place to keep many bots and channels and check which bots are alive (`getMe`).
- Broadcast one news item to many channels with per-channel delivery status (SENT/FAILED, error, Telegram message id).
- Scheduled publishing (`publishAt`), automatic retry of failed deliveries, handling of HTTP 429 `retry_after` (short waits are slept inline, long ones are deferred to the retry job).
- Subscriber-count history per channel (`getChatMemberCount`) stored as snapshots.

## Setup

1. In Telegram open `@BotFather`, run `/newbot`, copy the token.
2. Create a channel in Telegram (manually).
3. Channel settings -> Administrators -> Add administrator -> pick your bot, enable "Post messages".
4. Run the service (below) and register the bot, then the channel (`@channel_username` for public channels, or numeric `-100...` id for private ones).
5. Send news.

Run locally (Gradle installed, no wrapper in this project):

    gradle bootRun

Open http://localhost:8080 for the minimal dashboard.

Docker:

    docker compose up --build

Data is kept in `./data` (volume).

Tests (MockRestServiceServer, no network): `gradle test`

## Configuration (`application.yml`)

| Property | Default | Meaning |
|---|---|---|
| `telegram.api-base` | https://api.telegram.org | Bot API base URL |
| `telegram.max-rate-limit-wait-seconds` | 30 | Max inline sleep on 429 |
| `telegram.inline-retries` | 3 | Inline retries on 429 |
| `telegram.max-delivery-attempts` | 5 | Attempts before retry job gives up |
| `telegram.news-poll-ms` | 30000 | Scheduled news poll |
| `telegram.retry-poll-ms` | 60000 | Failed delivery retry poll |
| `telegram.stats-refresh-ms` | 600000 | Health check + subscriber snapshots |

## REST API

| Method | Path | Description |
|---|---|---|
| GET/POST | `/api/bots` | list / register (verified via getMe) |
| GET/PUT/DELETE | `/api/bots/{id}` | get / rename or change token / delete (409 if has channels) |
| GET | `/api/bots/{id}/health` | live getMe, stores status |
| GET/POST | `/api/channels` | list / register `{botId, chatId}` |
| GET/PUT/DELETE | `/api/channels/{id}` | get / update (re-verifies) / delete |
| POST | `/api/channels/{id}/verify` | re-verify |
| GET | `/api/channels/{id}/stats/history?limit=` | subscriber snapshots, newest first |
| POST | `/api/news` | `{title, body, channelIds[] or all:true, publishAt?}` |
| GET | `/api/news`, `/api/news/{id}` | news with deliveries |
| POST | `/api/news/{id}/retry` | resend FAILED deliveries now |
| GET | `/api/stats` | totals, per-channel stats, bots |
| POST | `/api/stats/refresh` | run health + snapshot job now |
| GET | `/api/health` | bot statuses |

Title and body are HTML-escaped; the message is sent as `<b>title</b>\n\nbody` with `parse_mode=HTML`.

## curl examples

    curl -X POST localhost:8080/api/bots -H "Content-Type: application/json" \
      -d '{"name":"News bot","token":"123456:ABC-DEF"}'

    curl -X POST localhost:8080/api/channels -H "Content-Type: application/json" \
      -d '{"botId":1,"chatId":"@my_channel"}'

    curl -X POST localhost:8080/api/news -H "Content-Type: application/json" \
      -d '{"title":"Hello","body":"First news","channelIds":[1]}'

    curl -X POST localhost:8080/api/news -H "Content-Type: application/json" \
      -d '{"title":"Later","body":"Scheduled","all":true,"publishAt":"2030-01-01T10:00:00Z"}'

    curl localhost:8080/api/stats
    curl localhost:8080/api/channels/1/stats/history

More in `requests.http`.

## Notes

- SQLite with Hikari pool size 1; HTTP calls to Telegram are never made inside a DB transaction.
- Schema is managed by Hibernate `ddl-auto=update`.
