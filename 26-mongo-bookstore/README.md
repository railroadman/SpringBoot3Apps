# 26-mongo-bookstore

Bookstore on Spring Data MongoDB (extends 06-mongodb).

## Run
```
gradle bootRun
```

## Features
- `GET /books` - dynamic filter (`q` full-text, `title`, `author`, `genre`*, `publisher`, `language`, `minPrice`, `maxPrice`, `minYear`, `maxYear`, `minRating`, `inStock`) + `page`, `size`, `sort`
- CRUD, `GET /books/isbn/{isbn}`, `/author/{a}`, `/top-rated`, `/low-stock`, `/published`, `/genres`
- Fast insert: `POST /books/bulk` (insertMany), `POST /books/import` (unordered bulk upsert by ISBN)
- `PATCH /books/{id}/stock?delta=` atomic `$inc` (conflict if stock goes negative), `POST /books/genre/{g}/raise?percent=`
- Aggregations: `/books/stats/genres`, `/stats/authors`, `/stats/price-buckets`
- Orders: `POST /orders`, `GET /orders/{id}`, `/orders/customer/{c}`, `POST /orders/{id}/cancel` (stock restored)

Indexes (auto-created): unique `isbn`, text on `title`+`description`, `authors`, `genres`, `year`, `price`, `rating`.
See `requests.http`.
