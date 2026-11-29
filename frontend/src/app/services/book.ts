import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface BookModel {
  id: number; titre: string; auteur: string; genre: string;
  description: string; imageUrl: string;
}

@Injectable({ providedIn: 'root' })
export class Book {
  private http = inject(HttpClient);
  private API = 'http://localhost:8080/api/books';

  getAll(q = '') {
    return this.http.get<BookModel[]>(this.API, { params: q ? { q } : {} });
  }
  getOne(id: number) {
    return this.http.get<BookModel>(`${this.API}/${id}`);
  }
}