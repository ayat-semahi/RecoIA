import { Component, inject, signal, OnInit } from '@angular/core';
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
  recherche = '';

  ngOnInit() { this.charger(); }

  charger() {
    this.service.getAll(this.recherche).subscribe(l => this.livres.set(l));
  }
}