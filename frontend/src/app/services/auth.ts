import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

const API = 'http://localhost:8080';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);

  login(email: string, password: string) {
    return this.http
      .post<{ token: string; nom: string; role: string }>(`${API}/api/auth/login`, { email, password })
      .pipe(tap(res => {
        localStorage.setItem('token', res.token);
        localStorage.setItem('nom', res.nom);
        localStorage.setItem('role', res.role);
        localStorage.setItem('userId', String(this.decode(res.token).userId));
      }));
  }

  register(nom: string, email: string, password: string, interets: string[]) {
    return this.http.post<{ message: string }>(`${API}/api/auth/register`, { nom, email, password, interets });
  }

  logout() { localStorage.clear(); }

  isLoggedIn(): boolean { return !!localStorage.getItem('token'); }
  get userId(): number { return Number(localStorage.getItem('userId')); }
  get nom(): string { return localStorage.getItem('nom') ?? ''; }
  get role(): string { return localStorage.getItem('role') ?? ''; }

  private decode(token: string) {
    return JSON.parse(atob(token.split('.')[1]));
  }
}