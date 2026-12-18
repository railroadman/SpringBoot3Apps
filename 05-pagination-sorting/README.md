# 05-pagination-sorting

Spring Data paging and sorting (`Pageable`, `Page` vs `Slice`) and JPA auditing (`@CreatedDate`, `@LastModifiedDate`). Spring Boot 3.5, Java 21, SQLite (`data/app.db`).

- `Page` runs an extra COUNT query (returns totalElements/totalPages).
- `Slice` skips COUNT (only tells whether there is a next slice).
- `@EnableJpaAuditing` + `AuditingEntityListener` fill `createdAt` / `updatedAt`.
- 25 products are seeded on first start.

## Run

    gradle bootRun

## Curl

    curl "localhost:8080/products"
    curl "localhost:8080/products?page=1&size=3&sort=price,desc&sort=name,asc"
    curl "localhost:8080/products?q=product 1&size=4"
    curl "localhost:8080/products/slice?page=0&size=10&sort=name,desc"
    curl -X POST localhost:8080/products -H "Content-Type: application/json" -d '{"name":"New item","price":9.99}'
    curl -X PUT localhost:8080/products/1 -H "Content-Type: application/json" -d '{"name":"Renamed","price":1.5}'

See also `requests.http`.
