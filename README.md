# Spring Boot 3 Quickstart Bundle

27 independent mini-projects. Spring Boot 3.5.x, Java 21, Gradle (Groovy DSL), SQLite (`data/app.db`). Exceptions: 06 uses embedded MongoDB; 21-25 need Docker (Kafka, Redis, PostgreSQL, Testcontainers); 26 is MongoDB; 27 is an Angular front-end (`npm install && npm start`).

No Gradle wrapper included: use a system Gradle. Run any project:

    cd NN-name
    gradle bootRun

None of the projects have been built or run yet. Versions (Boot, sqlite-jdbc, jjwt, flapdoodle) were picked without checking the repositories.

| # | Project | Topic |
|---|---------|-------|
| 01 | 01-rest-crud | REST CRUD, validation, @RestControllerAdvice |
| 02 | 02-jpa-hibernate-basics | EntityManager, JPQL, lifecycle callbacks |
| 03 | 03-jpa-relations | OneToMany/ManyToMany, fetch types, N+1, @EntityGraph |
| 04 | 04-spring-data-jpa | Derived queries, @Query, Specifications, projections |
| 05 | 05-pagination-sorting | Page/Slice, sorting, auditing |
| 06 | 06-mongodb | Spring Data MongoDB, embedded Mongo, aggregation |
| 07 | 07-flyway-migrations | Flyway + SQLite, ddl-auto=validate |
| 08 | 08-transactions | @Transactional, propagation, rollback rules |
| 09 | 09-websocket-stomp | STOMP chat, SockJS |
| 10 | 10-websocket-raw | Raw WebSocketHandler, broadcast |
| 11 | 11-security-basic | HTTP Basic + form login, JPA users |
| 12 | 12-security-jwt | JWT access + refresh |
| 13 | 13-security-roles | Roles, @PreAuthorize, RoleHierarchy |
| 14 | 14-security-oauth2-login | OAuth2 login (GitHub, Google) |
| 15 | 15-security-resource-server | Resource Server, self-issued JWT, scopes |
| 16 | 16-security-method-acl | PermissionEvaluator, owner-based access |
| 17 | 17-validation-i18n | Bean Validation, i18n, ProblemDetail |
| 18 | 18-actuator-observability | Actuator, Micrometer, custom health |
| 19 | 19-scheduling-async-events | @Scheduled, @Async, transactional events |
| 20 | 20-caching-testing | Caffeine cache, @DataJpaTest, @WebMvcTest |
| 21 | 21-kafka-docker | Spring Kafka (KRaft in Docker), REST -> topic -> @KafkaListener, key ordering |
| 22 | 22-redis-docker | Spring Data Redis in Docker: @Cacheable with TTL, key-value, JSON |
| 23 | 23-reactive-webflux-docker | WebFlux + R2DBC + PostgreSQL, Docker |
| 24 | 24-testcontainers | Integration tests with Testcontainers (PostgreSQL, Redis, Kafka) |
| 25 | 25-telegram-bot-manager | Telegram bots/channels management, news publishing, stats (RestClient) |
| 26 | 26-mongo-bookstore | Bookstore on Spring Data MongoDB: dynamic filters, paging, orders, stats |
| 27 | 27-bookstore-ui | Angular 20 + Tailwind 4 front-end for 26-mongo-bookstore |
