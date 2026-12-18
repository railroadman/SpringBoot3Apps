import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ApiService } from './api.service';
import { Order } from './models';

@Component({
  selector: 'app-cart',
  imports: [FormsModule, DatePipe],
  template: `
    <h2 class="mb-3 text-2xl font-extrabold">Cart</h2>
    @if (api.cart().length === 0) { <p class="muted">Cart is empty.</p> } @else {
      <div class="card divide-y divide-slate-200 dark:divide-slate-800">
        @for (l of api.cart(); track l.book.id) {
          <div class="flex flex-wrap items-center gap-3 p-4">
            <div class="min-w-48 flex-1">
              <div class="font-bold">{{ l.book.title }}</div>
              <div class="muted">{{ l.book.price.toFixed(2) }} each · {{ l.book.stock }} in stock</div>
            </div>
            <input type="number" min="1" [max]="l.book.stock" class="field w-20" [ngModel]="l.qty"
                   (ngModelChange)="api.setQty(l.book.id, $event)">
            <span class="w-24 text-right font-extrabold">{{ (l.book.price * l.qty).toFixed(2) }}</span>
            <button class="btn-ghost btn-sm" (click)="api.removeFromCart(l.book.id)">✕</button>
          </div>
        }
        <div class="flex flex-wrap items-center justify-between gap-3 p-4">
          <span class="text-xl font-extrabold">Total: {{ api.cartTotal().toFixed(2) }}</span>
          <div class="flex w-full flex-wrap gap-2 sm:w-auto">
            <input class="field min-w-40 flex-1 sm:w-56" placeholder="Customer name" [(ngModel)]="customer">
            <button class="btn" [disabled]="!customer.trim()" (click)="checkout()">Place order</button>
          </div>
        </div>
      </div>
    }
    @if (msg()) { <p class="mt-3 font-semibold" [class.text-red-600]="isError()" [class.text-green-600]="!isError()">{{ msg() }}</p> }

    <h2 class="mt-8 mb-3 text-2xl font-extrabold">My orders</h2>
    <div class="flex flex-wrap gap-2">
      <input class="field max-w-xs" placeholder="Customer name" [(ngModel)]="customer">
      <button class="btn-ghost" [disabled]="!customer.trim()" (click)="loadOrders()">Show orders</button>
    </div>
    <div class="mt-3 grid gap-3 md:grid-cols-2">
      @for (o of orders(); track o.id) {
        <div class="card p-4">
          <div class="flex items-center justify-between gap-2">
            <strong>{{ o.createdAt | date:'medium' }} — {{ o.total.toFixed(2) }}</strong>
            <span class="text-sm font-semibold" [class.text-green-600]="o.status === 'PLACED'" [class.text-red-600]="o.status !== 'PLACED'">{{ o.status }}</span>
          </div>
          <div class="muted mt-1">{{ summary(o) }}</div>
          @if (o.status === 'PLACED') { <button class="btn-ghost btn-sm mt-3" (click)="cancel(o)">Cancel order</button> }
        </div>
      }
    </div>
  `
})
export class Cart {
  api = inject(ApiService);
  customer = '';
  orders = signal<Order[]>([]);
  msg = signal('');
  isError = signal(false);

  summary(o: Order) { return o.items.map(i => `${i.title} ×${i.qty}`).join('; '); }

  checkout() {
    this.api.placeOrder(this.customer.trim()).subscribe({
      next: o => { this.api.clearCart(); this.say(`Order placed, total ${o.total.toFixed(2)}`, false); this.loadOrders(); },
      error: e => this.say(e.error?.detail ?? e.message, true)
    });
  }
  loadOrders() {
    if (this.customer.trim()) this.api.ordersOf(this.customer.trim()).subscribe(o => this.orders.set(o));
  }
  cancel(o: Order) {
    this.api.cancelOrder(o.id).subscribe({ next: () => this.loadOrders(), error: e => this.say(e.error?.detail ?? e.message, true) });
  }
  private say(m: string, err: boolean) { this.msg.set(m); this.isError.set(err); }
}
