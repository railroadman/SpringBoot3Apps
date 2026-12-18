import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="sticky top-0 z-10 border-b border-slate-200 bg-white/80 backdrop-blur dark:border-slate-800 dark:bg-slate-900/80">
      <div class="mx-auto flex max-w-7xl flex-wrap items-center gap-3 px-4 py-2.5 sm:px-6">
        <a routerLink="/" (click)="open.set(false)" class="flex items-center gap-2.5 text-xl font-extrabold">
          <span class="grid size-9 place-items-center rounded-xl bg-linear-to-br from-violet-500 to-fuchsia-500 text-white">B</span>
          Bookstore
        </a>
        <button class="btn-ghost ml-auto w-11 px-0 md:hidden" aria-label="Menu" (click)="open.set(!open())">{{ open() ? '✕' : '☰' }}</button>
        <nav (click)="open.set(false)"
             class="w-full flex-col gap-1 md:ml-auto md:flex md:w-auto md:flex-row" [class.flex]="open()" [class.hidden]="!open()">
          @for (l of links; track l.path) {
            <a [routerLink]="l.path" routerLinkActive="bg-violet-100 text-violet-700 dark:bg-violet-950 dark:text-violet-300"
               [routerLinkActiveOptions]="{exact: l.path === '/'}"
               class="rounded-full px-4 py-2 font-semibold text-slate-500 hover:bg-violet-50 hover:text-violet-700 dark:text-slate-300 dark:hover:bg-slate-800">
              {{ l.label }}
              @if (l.path === '/cart') {
                <b class="ml-1 rounded-full bg-violet-600 px-2 text-xs text-white">{{ api.cartCount() }}</b>
              }
            </a>
          }
        </nav>
      </div>
    </header>
    <main class="mx-auto max-w-7xl p-4 sm:p-6"><router-outlet /></main>
  `
})
export class App {
  api = inject(ApiService);
  open = signal(false);
  links = [
    { path: '/', label: 'Catalog' },
    { path: '/new', label: 'Add book' },
    { path: '/stats', label: 'Stats' },
    { path: '/cart', label: 'Cart' }
  ];
}
