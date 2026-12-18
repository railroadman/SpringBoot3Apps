# 24-testcontainers

Integration testing with Testcontainers on Spring Boot 3.5 / Java 21.

## What

Product CRUD REST service: Spring Data JPA on PostgreSQL, Redis cache on `GET /products/{id}`,
Kafka event on `product-created` after each create. The tests are the point.

## Problems solved

- Real DB instead of H2: native `ILIKE`, types and SQL dialect behave as in production.
- Reproducible infrastructure: every run gets fresh, pinned containers; nothing to install or clean up.
- No mocks for Redis/Kafka/DB: the real cache and the real broker are exercised.

## Tests

| Class | Shows |
|---|---|
| `ProductServiceTest` | Mockito unit test: mocked repository and KafkaTemplate, event published on create (no Docker) |
| `ProductControllerTest` | `@WebMvcTest` + `@MockitoBean ProductService`: CRUD, 404, bad JSON (no Docker) |
| `ProductRepositoryTest` | `@DataJpaTest` + `@AutoConfigureTestDatabase(replace=NONE)`, `@Container @ServiceConnection` Postgres |
| `AbstractIntegrationTest` + `ProductApiIT` | singleton containers in a static block, `@DynamicPropertySource`, Redis cache check, Kafka event asserted with Awaitility |
| `ServiceConnectionIT` | `@Import(ContainersConfig)`, containers as `@ServiceConnection` beans (Postgres, Redis via `name="redis"`, Kafka `apache/kafka`) |
| `TestApplication` | `SpringApplication.from(...).with(ContainersConfig.class)` dev-time launcher |

## Requirements

JDK 21, Gradle (no wrapper in this project). Docker only for `integrationTest`, `bootTestRun` and `ProductRepositoryTest`.

## Run

```
gradle test                       # fast mock tests (ProductServiceTest, ProductControllerTest), no Docker
gradle test jacocoTestReport      # same + coverage report: build/reports/jacoco/test/html/index.html
gradle integrationTest            # Testcontainers tests (@Tag("containers"), *IT), needs Docker
gradle bootTestRun   # app on :8080 with throwaway Postgres/Redis/Kafka containers
```

Plain local run with fixed ports: `docker compose up -d` then `gradle bootRun`.
Try endpoints from `requests.http`.
