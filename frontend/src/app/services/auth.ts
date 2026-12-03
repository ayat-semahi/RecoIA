import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

const API = 'http://localhost:8080';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);

  private _token = signal(localStorage.getItem('token') ?? '');
  private _nom = signal(localStorage.getItem('nom') ?? '');
  private _role = signal(localStorage.getItem('role') ?? '');

  login(email: string, password: string) {
    return this.http
      .post<{ token: string; nom: string; role: string; interets: string[] }>(`${API}/api/auth/login`, { email, password })
      .pipe(tap(res => {
        localStorage.setItem('token', res.token);
        localStorage.setItem('nom', res.nom);
        localStorage.setItem('role', res.role);
        localStorage.setItem('interets', JSON.stringify(res.interets ?? []));
        localStorage.setItem('userId', String(this.decode(res.token).userId));
        this._token.set(res.token);
        this._nom.set(res.nom);
        this._role.set(res.role);
      }));
  }

  register(nom: string, email: string, password: string, interets: string[]) {
    return this.http.post<{ message: string }>(`${API}/api/auth/register`, { nom, email, password, interets });
  }

  logout() {
    localStorage.clear();
    this._token.set('');
    this._nom.set('');
    this._role.set('');
  }

  isLoggedIn(): boolean { return !!this._token(); }
  get userId(): number { return Number(localStorage.getItem('userId')); }
  get nom(): string { return this._nom(); }
  get role(): string { return this._role(); }
  get interets(): string[] { return JSON.parse(localStorage.getItem('interets') ?? '[]'); }

  private decode(token: string) { return JSON.parse(atob(token.split('.')[1])); }
}