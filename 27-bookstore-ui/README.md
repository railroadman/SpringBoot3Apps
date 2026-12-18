# 27-bookstore-ui

Angular 20 (standalone, signals) + Tailwind CSS 4, responsive, light/dark front-end for `26-mongo-bookstore`: catalog with filters/paging/sort, cart + orders, stats, add book.

## Run
1. Start the backend (`26-mongo-bookstore`, port 8080).
2. In this folder:
```
npm install
npm start
```
Open http://localhost:4200. `proxy.conf.json` forwards `/books` and `/orders` to :8080 (no CORS setup needed).
