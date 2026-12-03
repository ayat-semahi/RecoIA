import { Routes } from '@angular/router';
import { Login } from './login/login';
import { BookList } from './book-list/book-list';
import { BookDetail } from './book-detail/book-detail';
import { Recommendations } from './recommendations/recommendations';
import { Favorites } from './favorites/favorites';
import { AdminDashboard } from './admin-dashboard/admin-dashboard';
import { AdminCatalog } from './admin-catalog/admin-catalog';
import { adminGuard } from './admin.guard';
import { authGuard } from './auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'books', component: BookList, canActivate: [authGuard] },
  { path: 'books/:id', component: BookDetail, canActivate: [authGuard] },
  { path: 'recommendations', component: Recommendations, canActivate: [authGuard] },
  { path: 'favorites', component: Favorites, canActivate: [authGuard] },
  { path: 'admin/catalog', component: AdminCatalog, canActivate: [adminGuard] },
  { path: 'admin', component: AdminDashboard, canActivate: [adminGuard] },
  { path: '', redirectTo: '/login', pathMatch: 'full' }
];