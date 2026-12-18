# 07 - Flyway migrations (SQLite)

Versioned Flyway migrations on SQLite; Hibernate only validates the schema (`ddl-auto=validate`).

- `V1__create_product.sql` - table
- `V2__add_category.sql` - new column + index
- `V3__seed_products.sql` - seed data
- DB file: `data/app.db`
- SQLite is supported by `flyway-core` itself; no extra Flyway module needed.

Try: edit the entity or a migration so they disagree - startup fails on validation.

## Run

    gradle bootRun

## Curl

    curl http://localhost:8080/migrations
    curl http://localhost:8080/products
    curl -X POST http://localhost:8080/products -H "Content-Type: application/json" -d "{\"name\":\"Monitor\",\"priceCents\":15900,\"category\":\"hardware\"}"
