import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Book, BookModel } from '../services/book';
import { Interaction } from '../services/interaction';
import { Auth } from '../services/auth';


@Component({
  selector: 'app-book-detail',
  imports: [RouterLink],
  templateUrl: './book-detail.html',
  styleUrl: './book-detail.css'
})
export class BookDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private books = inject(Book);
  private interactions = inject(Interaction);
  private auth = inject(Auth);

  livre = signal<BookModel | null>(null);
  message = signal('');
  private id = 0;

  ngOnInit() {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.books.getOne(this.id).subscribe(b => this.livre.set(b));
    if (this.auth.role !== 'ADMIN') {
      this.interactions.add(this.auth.userId, this.id, 'VIEW').subscribe();
    }
  }

  noter(n: number) {
    this.interactions.add(this.auth.userId, this.id, 'RATING', n)
      .subscribe(() => this.message.set(`Note de ${n}/5 enregistrée`));
  }

  favori() {
    this.interactions.add(this.auth.userId, this.id, 'FAVORITE')
      .subscribe(() => this.message.set('Ajouté aux favoris'));
  }
}