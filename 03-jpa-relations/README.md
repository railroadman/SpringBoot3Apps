# 03-jpa-relations

Spring Boot 3.5 + SQLite quickstart: OneToMany / ManyToOne / ManyToMany, fetch types, N+1 and `@EntityGraph`.

- `Author` 1 - N `Book` (`@OneToMany`, lazy), `Book` N - 1 `Author` (`@ManyToOne(LAZY)`; default is EAGER), `Book` N - N `Tag` (`@ManyToMany`, lazy).
- `GET /api/books/n-plus-one` - plain query, author/tags loaded lazily per book.
- `GET /api/books/entity-graph` - `@EntityGraph(attributePaths = {"author","tags"})`, one joined query.
- Response contains `sqlStatements` (Hibernate statistics) so the difference is visible.

## Run

```
gradle bootRun
```

Data is seeded on first start (4 authors, 12 books, 3 tags) into `data/app.db`.

## Try

```
curl http://localhost:8080/api/books/n-plus-one
curl http://localhost:8080/api/books/entity-graph
```

Expected: `sqlStatements` ~25 for n-plus-one vs 1 for entity-graph.
