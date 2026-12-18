# 22-redis-docker

Spring Boot 3.5 + Spring Data Redis + Docker quickstart (Java 21, Gradle Groovy, no wrapper).

## What
Redis 7 in Docker used from Spring Boot for five common jobs. Product entity lives in SQLite (`data/app.db`).

## Problems solved
- Caching: `@Cacheable` with 60s TTL, JSON values in Redis (slow DB call becomes instant).
- Key-value: `StringRedisTemplate` and a JSON `RedisTemplate`.
- Rate limiting: fixed window, `INCR` + `EXPIRE`, interceptor on `/api/limited/**` (5 req / 10s, then 429).
- Messaging: Pub/Sub via `RedisMessageListenerContainer` + publish endpoint.
- Leaderboards: sorted set (`ZINCRBY`, `ZREVRANGE`).

## Run
Local app, Redis in Docker:

    docker compose up -d redis
    gradle bootRun

Everything in Docker:

    docker compose up -d --build

Optional Redis Insight UI (http://localhost:5540, host `redis`):

    docker compose --profile tools up -d

## curl
    curl localhost:8080/api/products/1                 # slow first, fast after
    curl -X DELETE localhost:8080/api/products/1/cache
    curl -X PUT -H "Content-Type: text/plain" -d "hello" localhost:8080/api/kv/string/greeting
    curl localhost:8080/api/kv/string/greeting
    curl -X PUT -H "Content-Type: application/json" -d '{"name":"Ann"}' localhost:8080/api/kv/json/user1
    curl localhost:8080/api/kv/json/user1
    for i in 1 2 3 4 5 6 7; do curl -s -o /dev/null -w "%{http_code}\n" localhost:8080/api/limited/ping; done
    curl -X POST -H "Content-Type: text/plain" -d "hi" localhost:8080/api/pubsub/publish
    curl localhost:8080/api/pubsub/received
    curl -X POST "localhost:8080/api/leaderboard/alice?points=50"
    curl "localhost:8080/api/leaderboard/top?n=3"

See `requests.http` for the same calls.
