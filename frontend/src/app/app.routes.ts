import { Routes } from '@angular/router';
import { Login } from './login/login';
import { BookList } from './book-list/book-list';
import { BookDetail } from './book-detail/book-detail';
import { Recommendations } from './recommendations/recommendations';
import { AdminDashboard } from './admin-dashboard/admin-dashboard';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'books', component: BookList },
  { path: 'books/:id', component: BookDetail },
  { path: 'recommendations', component: Recommendations },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'admin', component: AdminDashboard }
];