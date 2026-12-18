# 21-kafka-docker

Spring Boot 3.5 + Spring Kafka + Kafka (KRaft, single node) in Docker. Orders are published over REST, consumed by a `@KafkaListener` group and persisted to SQLite (`data/app.db`).

## Problems solved
- **Async decoupling**: `POST /orders` returns `202` right after publishing; processing happens later in the consumer.
- **Ordering by key**: key = `customer`, so one customer's orders go to one partition and are processed in order (topic `orders` has 3 partitions).
- **Retries / DLT**: `DefaultErrorHandler` retries 3 times (1s apart), then `DeadLetterPublishingRecoverer` sends the record to `orders.DLT`. Customer `fail` simulates a poison message.
- **Consumer groups**: listener is in group `orders-group`; start more app instances and partitions are shared between them.

## Run
Option A - Kafka in Docker, app locally (needs JDK 21 and Gradle installed; no wrapper):

    docker compose up -d kafka
    gradle bootRun

App connects to `localhost:9092`. Optional UI: `docker compose --profile ui up -d` -> http://localhost:8081

Option B - everything in Docker:

    docker compose --profile app up -d --build

Inside compose the app uses `kafka:19092`; `./data` is mounted for the SQLite file.

## Try
    curl -X POST localhost:8080/orders -H "Content-Type: application/json" -d '{"orderId":"o-1","customer":"alice","amount":10.5}'
    curl -X POST localhost:8080/orders -H "Content-Type: application/json" -d '{"orderId":"o-bad","customer":"fail","amount":1}'
    curl localhost:8080/events

The `fail` order is not stored; after retries it shows up in the `orders.DLT` log line (`DEAD LETTER ...`) and in kafka-ui.

See also `requests.http`.
