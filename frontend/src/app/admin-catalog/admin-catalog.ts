import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Book, BookModel } from '../services/book';

@Component({
  selector: 'app-admin-catalog',
  imports: [FormsModule],
  templateUrl: './admin-catalog.html',
  styleUrl: './admin-catalog.css'
})
export class AdminCatalog implements OnInit {
  private service = inject(Book);

  livres = signal<BookModel[]>([]);
  message = signal('');
  form: Partial<BookModel> = {};

  ngOnInit() { this.charger(); }

  charger() {
    this.service.getAll().subscribe(l => this.livres.set(l));
  }

  modifier(b: BookModel) { this.form = { ...b }; }
  annuler() { this.form = {}; }

  enregistrer() {
    const obs = this.form.id
      ? this.service.update(this.form.id, this.form)
      : this.service.create(this.form);
    obs.subscribe(() => {
      this.message.set('Livre enregistré');
      this.form = {};
      this.charger();
    });
  }

  supprimer(b: BookModel) {
    if (!confirm(`Supprimer « ${b.titre} » ?`)) return;
    this.service.remove(b.id).subscribe(() => {
      this.message.set('Livre supprimé');
      this.charger();
    });
  }

  importer(ev: Event) {
    const input = ev.target as HTMLInputElement;
    const f = input.files?.[0];
    if (!f) return;
    this.service.importCsv(f).subscribe(m => {
      this.message.set(m);
      input.value = '';
      this.charger();
    });
  }
}