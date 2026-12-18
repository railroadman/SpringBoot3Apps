import { Component, OnInit, inject, signal } from '@angular/core';
import { ApiService } from './api.service';
import { AuthorStats, Book, GenreStats, PriceBucket } from './models';

@Component({
  selector: 'app-stats',
  template: `
    <div class="grid gap-4 lg:grid-cols-2">
      <section class="card p-4">
        <h3 class="mb-3 text-lg font-bold">By genre</h3>
        <div class="muted grid grid-cols-[1fr_3rem_4.5rem_3.5rem] gap-2 pb-1 font-semibold"><span>Genre</span><span>Books</span><span>Avg price</span><span>Stock</span></div>
        @for (g of genres(); track g.genre) {
          <div class="grid grid-cols-[1fr_3rem_4.5rem_3.5rem] gap-2 border-t border-slate-100 py-2 dark:border-slate-800">
            <span class="truncate">{{ g.genre }}</span><span>{{ g.books }}</span><span>{{ g.avgPrice.toFixed(2) }}</span><span>{{ g.totalStock }}</span>
          </div>
        }
      </section>

      <section class="card p-4">
        <h3 class="mb-3 text-lg font-bold">Price distribution</h3>
        @for (b of buckets(); track b.id) {
          <div class="my-2 flex items-center gap-3">
            <span class="muted w-14 shrink-0">{{ label(b.id) }}</span>
            <div class="h-4 rounded bg-linear-to-r from-violet-500 to-fuchsia-500" [style.width.%]="b.count / maxBucket() * 100"></div>
            <span class="text-sm">{{ b.count }}</span>
          </div>
        }
      </section>

      <section class="card p-4">
        <h3 class="mb-3 text-lg font-bold">Top authors</h3>
        @for (a of authors(); track a.author) {
          <div class="flex items-center justify-between gap-2 border-t border-slate-100 py-2 first:border-0 dark:border-slate-800">
            <span class="truncate">{{ a.author }}</span>
            <span class="muted shrink-0">{{ a.books }} books · ★ {{ a.avgRating.toFixed(2) }}</span>
          </div>
        }
      </section>

      <section class="card p-4">
        <h3 class="mb-3 text-lg font-bold">Top rated</h3>
        @for (b of top(); track b.id) {
          <div class="flex items-center justify-between gap-2 border-t border-slate-100 py-2 first:border-0 dark:border-slate-800">
            <span class="truncate">{{ b.title }}</span>
            <span class="muted shrink-0">★ {{ b.rating }} · {{ b.year }}</span>
          </div>
        }
      </section>
    </div>
  `
})
export class Stats implements OnInit {
  private api = inject(ApiService);
  genres = signal<GenreStats[]>([]);
  authors = signal<AuthorStats[]>([]);
  buckets = signal<PriceBucket[]>([]);
  top = signal<Book[]>([]);

  ngOnInit() {
    this.api.genreStats().subscribe(v => this.genres.set(v));
    this.api.authorStats().subscribe(v => this.authors.set(v));
    this.api.priceBuckets().subscribe(v => this.buckets.set(v));
    this.api.topRated().subscribe(v => this.top.set(v));
  }

  maxBucket() { return Math.max(1, ...this.buckets().map(b => b.count)); }
  label(id: number | string) { return typeof id === 'number' ? `${id}+` : String(id); }
}
