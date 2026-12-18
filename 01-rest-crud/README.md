# 01-rest-crud

Spring Boot 3.5 REST CRUD for `Product`: Spring Web, Bean Validation, global `@RestControllerAdvice` returning RFC 7807 `ProblemDetail`. SQLite (`data/app.db`) via JPA, `ddl-auto=update`.

## Run

    gradle bootRun

(Java 21, Gradle 8.5+; no wrapper included.)

## curl

    curl -X POST localhost:8080/api/products -H "Content-Type: application/json" -d "{\"name\":\"Keyboard\",\"price\":49.90,\"quantity\":10}"
    curl localhost:8080/api/products
    curl localhost:8080/api/products/1
    curl -X PUT localhost:8080/api/products/1 -H "Content-Type: application/json" -d "{\"name\":\"Keyboard v2\",\"price\":59.90,\"quantity\":5}"
    curl -X DELETE localhost:8080/api/products/1
    curl -X POST localhost:8080/api/products -H "Content-Type: application/json" -d "{\"name\":\"\",\"price\":-1,\"quantity\":-5}"   # 400
    curl localhost:8080/api/products/999   # 404

See also `requests.http`.