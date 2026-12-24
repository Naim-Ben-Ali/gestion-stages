import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../core/auth.service';
import { erreurChamp, messageErreur } from '../core/erreurs';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  template: `
    <div class="auth-page">
      <div class="auth-card">
        <div class="auth-brand">
          <span class="brand-mark brand-mark-lg">IIT</span>
          <h1>Gestion des stages</h1>
          <p>Connectez-vous à votre espace</p>
        </div>
        @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
        @else if (expiree()) { <div class="alert alert-warn">Votre session a expiré, reconnectez-vous.</div> }

        <form class="form" [formGroup]="form" (ngSubmit)="valider()">
          <label for="email">Email</label>
          <input id="email" type="email" formControlName="email" autocomplete="username" />
          @if (champ(form.controls.email); as m) { <span class="field-error">{{ m }}</span> }

          <label for="motDePasse">Mot de passe</label>
          <input id="motDePasse" type="password" formControlName="motDePasse" autocomplete="current-password" />
          @if (champ(form.controls.motDePasse); as m) { <span class="field-error">{{ m }}</span> }

          <button class="btn btn-primary btn-block" [disabled]="envoi()">{{ envoi() ? 'Connexion…' : 'Se connecter' }}</button>
        </form>
        <p class="hint">Les comptes sont créés par l'administrateur.</p>
      </div>
    </div>
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** ?expiree=1 : lu automatiquement dans l'URL. */
  readonly expiree = input<string>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const { email, motDePasse } = this.form.getRawValue();
    this.erreur.set(null);
    this.envoi.set(true);
    this.auth.connecter(email, motDePasse).subscribe({
      next: (r) => void this.router.navigateByUrl(AuthService.accueil(r.utilisateur.role)),
      error: (e) => {
        this.erreur.set(messageErreur(e));
        this.envoi.set(false);
      },
    });
  }
}
