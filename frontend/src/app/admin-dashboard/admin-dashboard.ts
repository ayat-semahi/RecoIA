import { Component, inject, signal, OnInit } from '@angular/core';
import { Interaction } from '../services/interaction';
import { Book } from '../services/book';

@Component({
  selector: 'app-admin-dashboard',
  imports: [],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {
  private interactions = inject(Interaction);
  private books = inject(Book);

  stats = signal<any>(null);
  titres = signal<Record<number, string>>({});

  ngOnInit() {
    this.books.getAll().subscribe(l => {
      const t: Record<number, string> = {};
      l.forEach(b => t[b.id] = b.titre);
      this.titres.set(t);
    });
    this.interactions.stats().subscribe(s => this.stats.set(s));
  }
}