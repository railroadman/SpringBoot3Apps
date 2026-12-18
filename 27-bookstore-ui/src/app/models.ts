export interface Book {
  id: string; isbn: string; title: string; authors: string[]; genres: string[];
  publisher: string; year: number; pages: number; price: number; stock: number;
  rating: number; language: string; description: string;
}
export type BookRequest = Omit<Book, 'id'>;

export interface Page<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number; }

export interface BookFilter {
  q?: string; title?: string; author?: string; genre?: string; publisher?: string; language?: string;
  minPrice?: number | null; maxPrice?: number | null; minYear?: number | null; maxYear?: number | null;
  minRating?: number | null; inStock?: boolean | null;
}

export interface OrderItem { bookId: string; isbn: string; title: string; qty: number; price: number; }
export interface Order { id: string; customer: string; items: OrderItem[]; total: number; status: string; createdAt: string; }

export interface GenreStats { genre: string; books: number; avgPrice: number; totalStock: number; }
export interface AuthorStats { author: string; books: number; avgRating: number; }
export interface PriceBucket { id: number | string; count: number; }
