import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../core/auth.service';
import { erreurChamp, reporterErreurs } from '../core/erreurs';
import { NotificationService } from '../core/notification.service';

@Component({
  selector: 'app-mot-de-passe',
  imports: [ReactiveFormsModule],
  template: `
    <div class="etroit">
      <div class="page-head"><h1>Changer mon mot de passe</h1></div>
      <form class="card form" [formGroup]="form" (ngSubmit)="valider()">
        @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }

        <label for="ancien">Ancien mot de passe</label>
        <input id="ancien" type="password" formControlName="ancienMotDePasse" autocomplete="current-password" />
        @if (champ(form.controls.ancienMotDePasse); as m) { <span class="field-error">{{ m }}</span> }

        <label for="nouveau">Nouveau mot de passe</label>
        <input id="nouveau" type="password" formControlName="nouveauMotDePasse" autocomplete="new-password" />
        @if (champ(form.controls.nouveauMotDePasse); as m) { <span class="field-error">{{ m }}</span> }

        <label for="confirmation">Confirmation</label>
        <input id="confirmation" type="password" formControlName="confirmation" autocomplete="new-password" />
        @if (champ(form.controls.confirmation); as m) { <span class="field-error">{{ m }}</span> }

        <button class="btn btn-primary" [disabled]="envoi()">Enregistrer</button>
      </form>
    </div>
  `,
})
export class MotDePasse {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  protected readonly form = inject(NonNullableFormBuilder).group({
    ancienMotDePasse: ['', Validators.required],
    nouveauMotDePasse: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    confirmation: ['', Validators.required],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const v = this.form.getRawValue();
    this.erreur.set(null);
    if (v.nouveauMotDePasse !== v.confirmation) {
      this.erreur.set('La confirmation ne correspond pas au nouveau mot de passe.');
      return;
    }
    this.envoi.set(true);
    this.auth.changerMotDePasse(v.ancienMotDePasse, v.nouveauMotDePasse).subscribe({
      next: () => {
        this.notifications.succes('Mot de passe modifié.');
        void this.router.navigateByUrl('/');
      },
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
