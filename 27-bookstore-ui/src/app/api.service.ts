import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AuthorStats, Book, BookFilter, BookRequest, GenreStats, Order, Page, PriceBucket
} from './models';

export interface CartLine { book: Book; qty: number; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  readonly cart = signal<CartLine[]>([]);
  readonly cartCount = computed(() => this.cart().reduce((s, l) => s + l.qty, 0));
  readonly cartTotal = computed(() => this.cart().reduce((s, l) => s + l.qty * l.book.price, 0));

  search(f: BookFilter, page: number, size: number, sort: string): Observable<Page<Book>> {
    let p = new HttpParams().set('page', page).set('size', size).set('sort', sort);
    for (const [k, v] of Object.entries(f)) {
      if (v !== null && v !== undefined && v !== '') p = p.set(k, String(v));
    }
    return this.http.get<Page<Book>>('/books', { params: p });
  }
  genres() { return this.http.get<string[]>('/books/genres'); }
  create(b: BookRequest) { return this.http.post<Book>('/books', b); }
  delete(id: string) { return this.http.delete<void>(`/books/${id}`); }
  adjustStock(id: string, delta: number) {
    return this.http.patch<Book>(`/books/${id}/stock`, null, { params: { delta } });
  }
  genreStats() { return this.http.get<GenreStats[]>('/books/stats/genres'); }
  authorStats(limit = 10) { return this.http.get<AuthorStats[]>('/books/stats/authors', { params: { limit } }); }
  priceBuckets() { return this.http.get<PriceBucket[]>('/books/stats/price-buckets'); }
  topRated() { return this.http.get<Book[]>('/books/top-rated'); }

  placeOrder(customer: string) {
    const items = this.cart().map(l => ({ bookId: l.book.id, qty: l.qty }));
    return this.http.post<Order>('/orders', { customer, items });
  }
  ordersOf(customer: string) { return this.http.get<Order[]>(`/orders/customer/${encodeURIComponent(customer)}`); }
  cancelOrder(id: string) { return this.http.post<Order>(`/orders/${id}/cancel`, null); }

  addToCart(book: Book) {
    this.cart.update(c => {
      const line = c.find(l => l.book.id === book.id);
      if (line) return c.map(l => l === line ? { ...l, qty: Math.min(l.qty + 1, book.stock) } : l);
      return [...c, { book, qty: 1 }];
    });
  }
  setQty(id: string, qty: number) {
    this.cart.update(c => c.map(l => l.book.id === id ? { ...l, qty: Math.max(1, Math.min(qty, l.book.stock)) } : l));
  }
  removeFromCart(id: string) { this.cart.update(c => c.filter(l => l.book.id !== id)); }
  clearCart() { this.cart.set([]); }
}
