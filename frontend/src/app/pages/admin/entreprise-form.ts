import { Component, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AdminApi } from '../../core/admin.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';

/** Création (sans :id dans l'URL) ou modification (avec :id). */
@Component({
  selector: 'app-entreprise-form',
  imports: [Etat, ReactiveFormsModule, RouterLink],
  template: `
    <div class="moyen">
      <p class="back"><a routerLink="/admin/entreprises">← Retour à la liste</a></p>
      <div class="page-head"><h1>{{ id() ? "Modifier l'entreprise" : 'Nouvelle entreprise' }}</h1></div>
      <app-etat [ressource]="existant" />
      <form class="card form" [formGroup]="form" (ngSubmit)="valider()">
        @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
        <div class="form-grid">
          <div>
            <label for="nom">Nom *</label>
            <input id="nom" type="text" formControlName="nom" />
            @if (champ(form.controls.nom); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="secteur">Secteur</label>
            <input id="secteur" type="text" formControlName="secteur" />
            @if (champ(form.controls.secteur); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="adresse">Adresse</label>
            <input id="adresse" type="text" formControlName="adresse" />
            @if (champ(form.controls.adresse); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="emailContact">Email de contact</label>
            <input id="emailContact" type="email" formControlName="emailContact" />
            @if (champ(form.controls.emailContact); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="telephone">Téléphone</label>
            <input id="telephone" type="tel" formControlName="telephone" />
            @if (champ(form.controls.telephone); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="tuteurEntreprise">Tuteur en entreprise</label>
            <input id="tuteurEntreprise" type="text" formControlName="tuteurEntreprise" />
            @if (champ(form.controls.tuteurEntreprise); as m) { <span class="field-error">{{ m }}</span> }
          </div>
        </div>
        <div class="form-actions">
          <button class="btn btn-primary" [disabled]="envoi()">Enregistrer</button>
          <a class="btn btn-ghost" routerLink="/admin/entreprises">Annuler</a>
        </div>
      </form>
    </div>
  `,
})
export class EntrepriseForm {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  readonly id = input(undefined, { transform: (v: string | undefined) => (v ? numberAttribute(v) : undefined) });

  protected readonly form = inject(NonNullableFormBuilder).group({
    nom: ['', [Validators.required, Validators.maxLength(150)]],
    secteur: ['', [Validators.maxLength(100)]],
    adresse: ['', [Validators.maxLength(255)]],
    emailContact: ['', [Validators.email, Validators.maxLength(150)]],
    telephone: ['', [Validators.maxLength(20)]],
    tuteurEntreprise: ['', [Validators.maxLength(150)]],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;
  protected readonly existant = rxResource({ params: () => this.id(), stream: ({ params }) => this.api.entreprise(params) });

  constructor() {
    // Modification : on remplit le formulaire dès que les données arrivent.
    effect(() => {
      if (!this.existant.hasValue()) return;
      const e = this.existant.value();
      this.form.patchValue({
        nom: e.nom,
        secteur: e.secteur ?? '',
        adresse: e.adresse ?? '',
        emailContact: e.emailContact ?? '',
        telephone: e.telephone ?? '',
        tuteurEntreprise: e.tuteurEntreprise ?? '',
      });
    });
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const v = this.form.getRawValue();
    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerEntreprise(this.id() ?? null, v).subscribe({
      next: () => {
        this.notifications.succes('Entreprise enregistrée.');
        void this.router.navigateByUrl('/admin/entreprises');
      },
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
