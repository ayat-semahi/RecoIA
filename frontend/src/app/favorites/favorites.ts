import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { Book, BookModel } from '../services/book';
import { Interaction } from '../services/interaction';
import { Auth } from '../services/auth';

interface Favori { ids: number[]; livre: BookModel; }

@Component({
  selector: 'app-favorites',
  imports: [RouterLink],
  templateUrl: './favorites.html',
  styleUrl: './favorites.css'
})
export class Favorites implements OnInit {
  private books = inject(Book);
  private interactions = inject(Interaction);
  private auth = inject(Auth);

  favoris = signal<Favori[]>([]);

  ngOnInit() { this.charger(); }

  charger() {
    forkJoin({
      inter: this.interactions.byUser(this.auth.userId, 'FAVORITE'),
      livres: this.books.getAll()
    }).subscribe(({ inter, livres }) => {
      const parId = new Map<number, BookModel>(
        livres.map(l => [l.id, l] as [number, BookModel]));
      const groupes = new Map<number, Favori>();
      for (const i of inter) {
        const livre = parId.get(i.bookId);
        if (!livre) continue;
        if (!groupes.has(i.bookId)) groupes.set(i.bookId, { ids: [], livre });
        groupes.get(i.bookId)!.ids.push(i.id);
      }
      this.favoris.set([...groupes.values()]);
    });
  }

  retirer(f: Favori) {
    forkJoin(f.ids.map(id => this.interactions.remove(id))).subscribe(() => this.charger());
  }
}