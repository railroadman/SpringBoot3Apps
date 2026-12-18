# 04 - Spring Data JPA

Repositories, derived queries, `@Query` (JPQL + native), Specifications, projections. Spring Boot 3.5, Java 21, SQLite (`data/app.db`).

## Run

```
gradle bootRun
```

Seed data (6 products) is inserted on first start.

## Where

- `ProductRepository` - derived queries, `@Query`, interface + DTO projections
- `ProductSpecs` - composable `Specification`s (null = ignored)
- `ProductController` - exposes each feature

## curl

```
curl localhost:8080/products/category/electronics
curl "localhost:8080/products/price-range?min=10&max=900"
curl "localhost:8080/products/search?q=o&page=0&size=2"
curl "localhost:8080/products/in-stock?min=10"
curl localhost:8080/products/out-of-stock
curl "localhost:8080/products/filter?category=electronics&maxPrice=1000&inStock=true"
curl localhost:8080/products/summary/books
curl localhost:8080/products/dto
```
