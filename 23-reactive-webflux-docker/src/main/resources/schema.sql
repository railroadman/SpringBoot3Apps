CREATE TABLE IF NOT EXISTS product (
    id    BIGSERIAL PRIMARY KEY,
    name  VARCHAR(100)   NOT NULL,
    price NUMERIC(10, 2) NOT NULL
);

INSERT INTO product (name, price)
SELECT v.name, v.price
FROM (VALUES ('Keyboard', 49.90), ('Mouse', 19.50), ('Monitor', 199.00)) AS v(name, price)
WHERE NOT EXISTS (SELECT 1 FROM product);
