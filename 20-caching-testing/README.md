# 20-caching-testing

Spring Boot 3.5 + Spring Cache (Caffeine: `@Cacheable`, `@CachePut`, `@CacheEvict`) + testing showcase
(`@DataJpaTest`, `@WebMvcTest`, `@SpringBootTest` + MockMvc, spring-security-test). SQLite in `data/app.db`.

Users (HTTP Basic): `user/user` (GET only), `admin/admin` (everything).

## Run

    gradle bootRun
    gradle test

## curl

    curl -u admin:admin -H "Content-Type: application/json" -d '{"name":"Laptop","price":999}' localhost:8080/api/products
    curl -u user:user localhost:8080/api/products/1
    curl -u admin:admin -X PUT -H "Content-Type: application/json" -d '{"name":"Laptop Pro","price":1299}' localhost:8080/api/products/1
    curl -u admin:admin -X DELETE localhost:8080/api/products/1
    curl -u admin:admin -X DELETE localhost:8080/api/products/cache

## Tests

- `ProductRepositoryTest` - `@DataJpaTest` on SQLite file `build/test-app.db`
- `ProductControllerTest` - `@WebMvcTest`, mocked service, `@WithMockUser`, `httpBasic`
- `ProductCachingIntegrationTest` - `@SpringBootTest` + MockMvc, `@MockitoSpyBean` verifies cache hits/put/evict