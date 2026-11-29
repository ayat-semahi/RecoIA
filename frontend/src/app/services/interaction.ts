import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class Interaction {
  private http = inject(HttpClient);
  private API = 'http://localhost:8080/api/interactions';

  add(userId: number, bookId: number, type: string, rating?: number) {
    return this.http.post(this.API, { userId, bookId, type, rating });
  }
  stats() {
  return this.http.get<any>(`${this.API}/stats`);
}
}