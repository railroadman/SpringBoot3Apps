# 06-mongodb

Spring Data MongoDB quickstart: `@Document`, `MongoRepository` (derived + `@Query`), `MongoTemplate` (`updateMulti`, aggregation).

## Run
```
gradle bootRun
```
Embedded Mongo (flapdoodle) is used, so no server is needed. **The first run downloads the Mongo binary** (needs internet, cached afterwards). Data is seeded on startup and lives only while the app runs.

## Real MongoDB
Edit `spring.data.mongodb.uri` in `application-real.properties`, then:
```
gradle bootRun --args="--spring.profiles.active=real"
```
(the profile excludes the embedded auto-configuration).

## curl
```
curl localhost:8080/products
curl localhost:8080/products/category/furniture
curl "localhost:8080/products/range?min=200&max=900"
curl localhost:8080/products/tag/portable
curl -X POST localhost:8080/products -H "Content-Type: application/json" -d '{"name":"Monitor","category":"electronics","price":250,"tags":["work"]}'
curl -X POST "localhost:8080/products/category/furniture/raise?percent=10"
curl localhost:8080/products/stats
```
