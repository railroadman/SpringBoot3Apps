import { Routes } from '@angular/router';
import { Catalog } from './catalog';
import { Cart } from './cart';
import { Stats } from './stats';
import { BookForm } from './book-form';

export const routes: Routes = [
  { path: '', component: Catalog },
  { path: 'cart', component: Cart },
  { path: 'stats', component: Stats },
  { path: 'new', component: BookForm },
  { path: '**', redirectTo: '' }
];
