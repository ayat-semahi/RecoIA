import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Book, BookModel } from '../services/book';

@Component({
  selector: 'app-book-list',
  imports: [FormsModule, RouterLink],
  templateUrl: './book-list.html',
  styleUrl: './book-list.css'
})
export class BookList implements OnInit {
  private service = inject(Book);
  livres = signal<BookModel[]>([]);
  genreChoisi = signal('');
  recherche = '';

  genres = computed(() =>
    [...new Set(this.livres().map(l => l.genre))].filter(g => g).sort());

  affiches = computed(() =>
    this.genreChoisi() ? this.livres().filter(l => l.genre === this.genreChoisi()) : this.livres());

  ngOnInit() { this.charger(); }

  charger() {
    this.service.search(this.recherche).subscribe(l => this.livres.set(l));
  }
}