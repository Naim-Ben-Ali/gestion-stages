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
  selector: 'app-etudiant-form',
  imports: [Etat, ReactiveFormsModule, RouterLink],
  template: `
    <div class="moyen">
      <p class="back"><a routerLink="/admin/etudiants">← Retour à la liste</a></p>
      <div class="page-head"><h1>{{ id() ? "Modifier l'étudiant" : 'Nouvel étudiant' }}</h1></div>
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
            <label for="prenom">Prénom *</label>
            <input id="prenom" type="text" formControlName="prenom" />
            @if (champ(form.controls.prenom); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="email">Email *</label>
            <input id="email" type="email" formControlName="email" />
            @if (champ(form.controls.email); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="telephone">Téléphone</label>
            <input id="telephone" type="tel" formControlName="telephone" />
            @if (champ(form.controls.telephone); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="matricule">Matricule *</label>
            <input id="matricule" type="text" formControlName="matricule" />
            @if (champ(form.controls.matricule); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="filiere">Filière</label>
            <input id="filiere" type="text" formControlName="filiere" />
            @if (champ(form.controls.filiere); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="niveau">Niveau</label>
            <input id="niveau" type="text" formControlName="niveau" />
            @if (champ(form.controls.niveau); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          @if (!id()) {
          <div>
            <label for="motDePasse">Mot de passe initial *</label>
            <input id="motDePasse" type="password" formControlName="motDePasse" autocomplete="new-password" />
            @if (champ(form.controls.motDePasse); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          }
        </div>
        <div class="form-actions">
          <button class="btn btn-primary" [disabled]="envoi()">Enregistrer</button>
          <a class="btn btn-ghost" routerLink="/admin/etudiants">Annuler</a>
        </div>
      </form>
    </div>
  `,
})
export class EtudiantForm {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  readonly id = input(undefined, { transform: (v: string | undefined) => (v ? numberAttribute(v) : undefined) });

  protected readonly form = inject(NonNullableFormBuilder).group({
    nom: ['', [Validators.required, Validators.maxLength(80)]],
    prenom: ['', [Validators.required, Validators.maxLength(80)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    telephone: ['', [Validators.maxLength(20)]],
    matricule: ['', [Validators.required, Validators.maxLength(20)]],
    filiere: ['', [Validators.maxLength(100)]],
    niveau: ['', [Validators.maxLength(30)]],
    motDePasse: ['', [Validators.minLength(8), Validators.maxLength(72)]],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;
  protected readonly existant = rxResource({ params: () => this.id(), stream: ({ params }) => this.api.etudiant(params) });

  constructor() {
    // Modification : on remplit le formulaire dès que les données arrivent.
    effect(() => {
      if (!this.existant.hasValue()) return;
      const e = this.existant.value();
      this.form.patchValue({
        nom: e.nom,
        prenom: e.prenom,
        email: e.email,
        telephone: e.telephone ?? '',
        matricule: e.matricule,
        filiere: e.filiere ?? '',
        niveau: e.niveau ?? '',
      });
    });
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    const motDePasse = this.form.controls.motDePasse;
    if (!this.id() && !motDePasse.value) {
      motDePasse.setErrors({ required: true });
    }
    if (this.form.invalid) return;

    const v = this.form.getRawValue();
    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerEtudiant(this.id() ?? null, { ...v, motDePasse: this.id() ? null : v.motDePasse }).subscribe({
      next: () => {
        this.notifications.succes('Étudiant enregistré.');
        void this.router.navigateByUrl('/admin/etudiants');
      },
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
