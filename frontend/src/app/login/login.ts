import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../services/auth';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private auth = inject(Auth);
  private router = inject(Router);

  modeInscription = signal(false);
  message = signal('');

  nom = '';
  email = '';
  password = '';
  interets = '';

  valider() {
    this.message.set('');
    if (this.modeInscription()) {
      const liste = this.interets.split(',').map(s => s.trim()).filter(s => s);
      this.auth.register(this.nom, this.email, this.password, liste).subscribe({
        next: () => {
          this.message.set('Inscription réussie, vous pouvez vous connecter.');
          this.modeInscription.set(false);
        },
        error: e => this.message.set(e.error?.message ?? 'Erreur lors de l\'inscription')
      });
    } else {
      this.auth.login(this.email, this.password).subscribe({
        next: () => this.router.navigate(['/books']),
        error: () => this.message.set('Email ou mot de passe incorrect')
      });
    }
  }
}