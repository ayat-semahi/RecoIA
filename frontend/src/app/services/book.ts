import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs';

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

  // Recherche via GraphQL (passe par la gateway)
  search(q = '', genre = '') {
    const query = `query($q: String, $genre: String) {
      books(q: $q, genre: $genre) { id titre auteur genre description imageUrl }
    }`;
    return this.http
      .post<any>('http://localhost:8080/graphql', { query, variables: { q, genre } })
      .pipe(map(r => r.data.books as BookModel[]));
  }

  create(b: Partial<BookModel>) {
    return this.http.post<BookModel>(this.API, b);
  }
  update(id: number, b: Partial<BookModel>) {
    return this.http.put<BookModel>(`${this.API}/${id}`, b);
  }
  remove(id: number) {
    return this.http.delete<void>(`${this.API}/${id}`);
  }
  importCsv(file: File) {
    const f = new FormData();
    f.append('file', file);
    return this.http.post(`${this.API}/import`, f, { responseType: 'text' });
  }
}