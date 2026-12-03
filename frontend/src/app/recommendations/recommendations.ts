import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Reco, RecoModel } from '../services/reco';
import { Interaction } from '../services/interaction';
import { Auth } from '../services/auth';

@Component({
  selector: 'app-recommendations',
  imports: [RouterLink],
  templateUrl: './recommendations.html',
  styleUrl: './recommendations.css'
})
export class Recommendations implements OnInit {
  private reco = inject(Reco);
  private interactions = inject(Interaction);
  private auth = inject(Auth);

  liste = signal<RecoModel[]>([]);

  ngOnInit() { this.charger(); }

  charger() {
    this.reco.get(this.auth.userId, this.auth.interets).subscribe(l => this.liste.set(l));
  }

  retour(bookId: number, convient: boolean) {
    this.interactions
      .add(this.auth.userId, bookId, convient ? 'FEEDBACK_YES' : 'FEEDBACK_NO')
      .subscribe(() => this.charger());
  }
}