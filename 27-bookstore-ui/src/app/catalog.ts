import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { Book, BookFilter, Page } from './models';

@Component({
  selector: 'app-catalog',
  imports: [FormsModule],
  template: `
    <section class="mb-4 rounded-3xl bg-linear-to-br from-violet-600 via-purple-500 to-pink-500 p-5 text-white sm:p-8 lg:p-10">
      <h1 class="mb-4 text-2xl font-extrabold sm:text-4xl">Find your next book</h1>
      <div class="flex flex-wrap gap-2">
        <input class="field min-w-60 flex-1 border-0" placeholder="Search title or description…"
               [(ngModel)]="f.q" (keyup.enter)="reload()">
        <button class="btn bg-none! bg-white! text-violet-700!" (click)="reload()">Search</button>
        <button class="btn-ghost border-white/30! bg-white/15! text-white! md:hidden" (click)="showFilters.set(!showFilters())">
          Filters {{ showFilters() ? '▲' : '▼' }}
        </button>
      </div>
    </section>

    <div class="card mb-4 grid-cols-2 items-center gap-2.5 p-4 sm:grid-cols-3 lg:grid-cols-5 md:grid"
         [class.grid]="showFilters()" [class.hidden]="!showFilters()">
      <input class="field" placeholder="Title contains" [(ngModel)]="f.title" (keyup.enter)="reload()">
      <input class="field" placeholder="Author" [(ngModel)]="f.author" (keyup.enter)="reload()">
      <select class="field" [(ngModel)]="f.genre" (change)="reload()">
        <option value="">All genres</option>
        @for (g of genres(); track g) { <option [value]="g">{{ g }}</option> }
      </select>
      <select class="field" [(ngModel)]="f.language" (change)="reload()">
        <option value="">Any language</option><option>en</option><option>ru</option><option>de</option>
      </select>
      <input class="field" type="number" placeholder="Min rating" step="0.5" min="0" max="5" [(ngModel)]="f.minRating">
      <input class="field" type="number" placeholder="Min price" [(ngModel)]="f.minPrice">
      <input class="field" type="number" placeholder="Max price" [(ngModel)]="f.maxPrice">
      <input class="field" type="number" placeholder="Year from" [(ngModel)]="f.minYear">
      <input class="field" type="number" placeholder="Year to" [(ngModel)]="f.maxYear">
      <label class="flex items-center gap-2 text-sm">
        <input type="checkbox" class="size-4 accent-violet-600" [ngModel]="f.inStock === true"
               (ngModelChange)="f.inStock = $event ? true : null"> In stock only
      </label>
      <div class="col-span-full flex gap-2">
        <button class="btn flex-1 sm:flex-none" (click)="reload()">Apply</button>
        <button class="btn-ghost flex-1 sm:flex-none" (click)="reset()">Reset</button>
      </div>
    </div>

    <div class="mb-3 flex flex-wrap items-center justify-between gap-2">
      <span class="muted">
        @if (loading()) { Loading… } @else { {{ data()?.totalElements ?? 0 }} books }
        @if (error()) { <span class="text-red-600"> — {{ error() }}</span> }
      </span>
      <select class="field w-auto" [(ngModel)]="sort" (change)="reload()" aria-label="Sort">
        <option value="title,asc">Title A–Z</option>
        <option value="price,asc">Price: low to high</option>
        <option value="price,desc">Price: high to low</option>
        <option value="rating,desc">Top rated</option>
        <option value="year,desc">Newest</option>
      </select>
    </div>

    <div class="grid grid-cols-1 gap-4 min-[480px]:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5">
      @for (b of data()?.content ?? []; track b.id) {
        <article class="card flex flex-col overflow-hidden transition hover:-translate-y-0.5 hover:shadow-lg">
          <div class="flex h-36 flex-col justify-between p-4 text-white" [style.background]="cover(b)">
            <span class="text-[11px] uppercase tracking-widest opacity-85">{{ b.genres[0] ?? 'book' }}</span>
            <span class="line-clamp-3 text-lg leading-tight font-extrabold">{{ b.title }}</span>
            <span class="self-end rounded-full bg-black/30 px-2.5 text-sm">★ {{ b.rating }}</span>
          </div>
          <div class="flex flex-1 flex-col gap-1 p-4">
            <h3 class="line-clamp-2 font-bold">{{ b.title }}</h3>
            <div class="muted">{{ b.authors.join(', ') }}</div>
            <div class="muted">{{ b.year }} · {{ b.publisher }} · {{ b.pages }} pp</div>
            <div class="mt-1">
              @for (g of b.genres; track g) { <span class="chip mr-1">{{ g }}</span> }
              <span class="chip">{{ b.language }}</span>
            </div>
            <div class="mt-auto flex items-center justify-between pt-2">
              <span class="text-xl font-extrabold">{{ b.price.toFixed(2) }}</span>
              <span class="text-sm" [class.text-green-600]="b.stock > 0" [class.text-red-600]="b.stock === 0">
                {{ b.stock > 0 ? b.stock + ' in stock' : 'sold out' }}
              </span>
            </div>
            <div class="flex gap-2 pt-2">
              <button class="btn flex-1" [disabled]="b.stock === 0" (click)="api.addToCart(b)">Add to cart</button>
              <button class="btn-ghost btn-sm" title="Add 5 copies" (click)="restock(b)">+5</button>
              <button class="btn-ghost btn-sm" title="Delete" (click)="remove(b)">🗑</button>
            </div>
          </div>
        </article>
      }
    </div>

    @if (data(); as d) {
      <div class="my-6 flex items-center justify-center gap-4">
        <button class="btn-ghost" [disabled]="page === 0" (click)="go(page - 1)">‹ Prev</button>
        <span class="muted">Page {{ page + 1 }} / {{ d.totalPages || 1 }}</span>
        <button class="btn-ghost" [disabled]="page + 1 >= d.totalPages" (click)="go(page + 1)">Next ›</button>
      </div>
    }
  `
})
export class Catalog implements OnInit {
  api = inject(ApiService);
  f: BookFilter = {};
  sort = 'title,asc';
  page = 0;
  readonly size = 24;
  data = signal<Page<Book> | null>(null);
  genres = signal<string[]>([]);
  loading = signal(false);
  error = signal('');
  showFilters = signal(false);

  ngOnInit() {
    this.api.genres().subscribe(g => this.genres.set(g));
    this.load();
  }

  cover(b: Book) {
    let h = 0;
    for (const c of b.title) h = (h * 31 + c.charCodeAt(0)) % 360;
    return `linear-gradient(145deg, hsl(${h} 70% 50%), hsl(${(h + 50) % 360} 70% 38%))`;
  }

  reload() { this.page = 0; this.load(); }
  go(p: number) { this.page = p; this.load(); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  reset() { this.f = {}; this.sort = 'title,asc'; this.reload(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.search(this.f, this.page, this.size, this.sort).subscribe({
      next: d => { this.data.set(d); this.loading.set(false); },
      error: e => { this.error.set(e.error?.detail ?? e.message); this.loading.set(false); }
    });
  }

  restock(b: Book) { this.api.adjustStock(b.id, 5).subscribe(() => this.load()); }
  remove(b: Book) { if (confirm(`Delete "${b.title}"?`)) this.api.delete(b.id).subscribe(() => this.load()); }
}
