# 02-jpa-hibernate-basics

Spring Boot 3.5 + Hibernate/JPA on SQLite (`data/app.db`, ddl-auto=update).

Shows: `@Entity`, `EntityManager` (persist/find/remove, dirty checking), JPQL (select, params, aggregate, bulk update), lifecycle callbacks (`@PrePersist`, `@PostPersist`, `@PreUpdate`, `@PostUpdate`, `@PreRemove`, `@PostRemove`, `@PostLoad`). Callbacks print `[callback] ...` to the console. Bulk JPQL update does NOT trigger callbacks.

## Run

    gradle bootRun

## curl

    curl -X POST localhost:8080/products -H "Content-Type: application/json" -d "{\"name\":\"Laptop\",\"category\":\"electronics\",\"price\":1200.50}"
    curl localhost:8080/products
    curl localhost:8080/products/1
    curl -X PUT localhost:8080/products/1 -H "Content-Type: application/json" -d "{\"name\":\"Laptop Pro\",\"category\":\"electronics\",\"price\":1500}"
    curl "localhost:8080/products/search?category=electronics&minPrice=1000"
    curl localhost:8080/products/stats
    curl -X POST "localhost:8080/products/raise?category=electronics&percent=10"
    curl -X DELETE localhost:8080/products/1

See `requests.http` for the same calls.
