import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from './api.service';

@Component({
  selector: 'app-book-form',
  imports: [FormsModule],
  template: `
    <h2 class="mb-3 text-2xl font-extrabold">Add book</h2>
    <form class="card grid gap-4 p-4 sm:grid-cols-2 sm:p-6 lg:grid-cols-3" (ngSubmit)="save()">
      <label class="lbl">ISBN <input class="field" name="isbn" required [(ngModel)]="m.isbn"></label>
      <label class="lbl">Title <input class="field" name="title" required [(ngModel)]="m.title"></label>
      <label class="lbl">Authors (comma separated) <input class="field" name="authors" required [(ngModel)]="m.authors"></label>
      <label class="lbl">Genres (comma separated) <input class="field" name="genres" [(ngModel)]="m.genres"></label>
      <label class="lbl">Publisher <input class="field" name="publisher" [(ngModel)]="m.publisher"></label>
      <label class="lbl">Language <input class="field" name="language" [(ngModel)]="m.language"></label>
      <label class="lbl">Year <input class="field" type="number" name="year" required [(ngModel)]="m.year"></label>
      <label class="lbl">Pages <input class="field" type="number" name="pages" [(ngModel)]="m.pages"></label>
      <label class="lbl">Price <input class="field" type="number" step="0.01" name="price" required [(ngModel)]="m.price"></label>
      <label class="lbl">Stock <input class="field" type="number" name="stock" [(ngModel)]="m.stock"></label>
      <label class="lbl">Rating (0-5) <input class="field" type="number" step="0.1" min="0" max="5" name="rating" [(ngModel)]="m.rating"></label>
      <label class="lbl sm:col-span-2 lg:col-span-3">Description <input class="field" name="description" [(ngModel)]="m.description"></label>
      <div class="flex items-center gap-3 sm:col-span-2 lg:col-span-3">
        <button class="btn w-full sm:w-auto" type="submit">Save</button>
        @if (error()) { <span class="text-red-600">{{ error() }}</span> }
      </div>
    </form>
  `,
  styles: `.lbl { display:flex; flex-direction:column; gap:4px; font-size:13px; opacity:.8; }`
})
export class BookForm {
  private api = inject(ApiService);
  private router = inject(Router);
  error = signal('');
  m = { isbn: '', title: '', authors: '', genres: '', publisher: '', language: 'en', year: 2024,
        pages: 200, price: 10, stock: 10, rating: 4, description: '' };

  save() {
    const split = (s: string) => s.split(',').map(x => x.trim()).filter(Boolean);
    this.api.create({ ...this.m, authors: split(this.m.authors), genres: split(this.m.genres) }).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: e => this.error.set(e.error?.detail ?? e.message)
    });
  }
}
