import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BookModel } from './book';

export interface RecoModel { book: BookModel; score: number; }

@Injectable({ providedIn: 'root' })
export class Reco {
  private http = inject(HttpClient);

  get(userId: number, interets: string[] = []) {
    const params: any = {};
    if (interets.length) params.interets = interets.join(',');
    return this.http.get<RecoModel[]>(
      `http://localhost:8080/api/recommendations/${userId}`, { params });
  }
}