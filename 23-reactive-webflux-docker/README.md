# 23 - Reactive WebFlux + R2DBC + Docker

Spring Boot 3.5 / Java 21 mini-project: non-blocking web stack (WebFlux + Reactor) over a non-blocking DB driver (Spring Data R2DBC + PostgreSQL), packaged with Docker.

SQLite has no good R2DBC driver, so PostgreSQL 16 runs in docker-compose (`io.r2dbc:r2dbc-postgresql`). Schema is applied at startup by a `ConnectionFactoryInitializer` (`schema.sql`).

## Problems solved

- **Non-blocking IO** - a few event-loop threads serve requests; no thread is parked waiting for the DB or network.
- **Many concurrent connections** - memory cost per idle connection is tiny (no thread per request).
- **Streaming** - `Flux` results and Server-Sent Events are first-class.
- **Backpressure** - subscribers signal demand (`request(n)`, `limitRate`), so fast producers do not overwhelm slow consumers.

## Blocking vs reactive

| | Blocking (MVC + JDBC/JPA) | Reactive (WebFlux + R2DBC) |
|---|---|---|
| Model | thread per request | event loop, few threads |
| Return types | `T`, `List<T>` | `Mono<T>`, `Flux<T>` |
| DB access | JDBC (blocks) | R2DBC (async) |
| Good for | simple CRUD, CPU-bound, JPA relations | high concurrency, streaming, IO-bound fan-out |
| Pitfalls | thread pool exhaustion | one blocking call on an event-loop thread stalls everything; harder debugging; nothing happens until you subscribe |

Rule: do not call blocking code (JDBC, `Thread.sleep`, `.block()`) inside a reactive chain. R2DBC is not an ORM - no lazy relations, no JPA.

## What is inside

| Demo | Where |
|---|---|
| Annotated controller returning Mono/Flux | `ProductController` |
| Functional endpoint | `FunctionalRoutes` (`/fn/hello`) |
| `ReactiveCrudRepository` + R2DBC | `ProductRepository`, `Product` |
| SSE (`Flux.interval`) | `/stream/ticks`, `/stream/products` |
| WebClient calling the app itself | `DemoController` (`/demo/client`, `/demo/client-sse`) |
| flatMap concurrency, zip, retry, onErrorResume, limitRate | `Operators`, `/demo/operators` |
| Global error handling (ProblemDetail) | `GlobalErrorHandler` |
| Tests | `OperatorsTest` (StepVerifier), `ProductControllerTest` (WebTestClient, mocked repository) |

## Run

Local app + Docker DB:

```
docker compose up -d db
gradle bootRun
```

Everything in Docker (multi-stage build, eclipse-temurin 21):

```
docker compose up -d --build
```

Tests (no DB needed): `gradle test`

Stop: `docker compose down`.

## curl

```
curl http://localhost:8080/products
curl "http://localhost:8080/products?name=key"
curl http://localhost:8080/products/1
curl http://localhost:8080/products/999
curl -X POST http://localhost:8080/products -H "Content-Type: application/json" -d "{\"name\":\"Cable\",\"price\":5.25}"
curl -X POST http://localhost:8080/products -H "Content-Type: application/json" -d "{\"name\":\"Bad\",\"price\":-1}"
curl -X DELETE http://localhost:8080/products/1
curl -N http://localhost:8080/stream/ticks
curl -N http://localhost:8080/stream/products
curl http://localhost:8080/fn/hello
curl http://localhost:8080/demo/client
curl -N http://localhost:8080/demo/client-sse
curl http://localhost:8080/demo/operators
```
