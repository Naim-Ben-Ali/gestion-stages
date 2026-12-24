import { Component, effect, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { of } from 'rxjs';

import { AdminApi } from '../../core/admin.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';

/** Création (sans :id dans l'URL) ou modification (avec :id). L'encadrant s'affecte ensuite sur la page du stage. */
@Component({
  selector: 'app-stage-form',
  imports: [Etat, ReactiveFormsModule, RouterLink],
  template: `
    <div class="moyen">
      <p class="back"><a [routerLink]="retour()">← Retour</a></p>
      <div class="page-head"><h1>{{ id() ? 'Modifier le stage' : 'Nouveau stage' }}</h1></div>
      <app-etat [ressource]="existant" />
      <app-etat [ressource]="entreprises" />
      <form class="card form" [formGroup]="form" (ngSubmit)="valider()">
        @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }

        <label for="sujet">Sujet *</label>
        <input id="sujet" formControlName="sujet" />
        @if (champ(form.controls.sujet); as m) { <span class="field-error">{{ m }}</span> }

        <label for="description">Description</label>
        <textarea id="description" rows="4" formControlName="description"></textarea>
        @if (champ(form.controls.description); as m) { <span class="field-error">{{ m }}</span> }

        <div class="form-grid">
          <div>
            <label for="dateDebut">Date de début *</label>
            <input id="dateDebut" type="date" formControlName="dateDebut" />
            @if (champ(form.controls.dateDebut); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          <div>
            <label for="dateFin">Date de fin *</label>
            <input id="dateFin" type="date" formControlName="dateFin" />
            @if (champ(form.controls.dateFin); as m) { <span class="field-error">{{ m }}</span> }
          </div>
          @if (!id()) {
            <div>
              <label for="etudiantId">Étudiant *</label>
              <select id="etudiantId" formControlName="etudiantId">
                <option [ngValue]="null">Choisir…</option>
                @for (e of etudiants.value(); track e.id) { <option [ngValue]="e.id">{{ e.prenom }} {{ e.nom }} ({{ e.matricule }})</option> }
              </select>
              <span class="field-help">Seuls les étudiants sans stage actif sont proposés.</span>
              @if (champ(form.controls.etudiantId); as m) { <span class="field-error">{{ m }}</span> }
            </div>
          }
          <div>
            <label for="entrepriseId">Entreprise *</label>
            <select id="entrepriseId" formControlName="entrepriseId">
              <option [ngValue]="null">Choisir…</option>
              @for (e of entreprises.value(); track e.id) { <option [ngValue]="e.id">{{ e.nom }}</option> }
            </select>
            @if (champ(form.controls.entrepriseId); as m) { <span class="field-error">{{ m }}</span> }
          </div>
        </div>
        <div class="form-actions">
          <button class="btn btn-primary" [disabled]="envoi()">Enregistrer</button>
          <a class="btn btn-ghost" [routerLink]="retour()">Annuler</a>
        </div>
      </form>
    </div>
  `,
})
export class StageForm {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  readonly id = input(undefined, { transform: (v: string | undefined) => (v ? numberAttribute(v) : undefined) });

  protected readonly form = inject(NonNullableFormBuilder).group({
    sujet: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', Validators.maxLength(2000)],
    dateDebut: ['', Validators.required],
    dateFin: ['', Validators.required],
    entrepriseId: new FormControl<number | null>(null, Validators.required),
    etudiantId: new FormControl<number | null>(null),
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  protected readonly existant = rxResource({ params: () => this.id(), stream: ({ params }) => this.api.stage(params) });
  protected readonly entreprises = rxResource({ stream: () => this.api.entreprises() });
  protected readonly etudiants = rxResource({
    params: () => ({ creation: !this.id() }),
    stream: ({ params }) => (params.creation ? this.api.etudiantsSansStage() : of([])),
    defaultValue: [],
  });

  constructor() {
    effect(() => {
      if (!this.existant.hasValue()) return;
      const { stage } = this.existant.value();
      this.form.patchValue({
        sujet: stage.sujet,
        description: stage.description ?? '',
        dateDebut: stage.dateDebut,
        dateFin: stage.dateFin,
        entrepriseId: stage.entreprise.id,
      });
    });
  }

  protected retour(): string {
    return this.id() ? `/admin/stages/${this.id()}` : '/admin/stages';
  }

  protected valider(): void {
    const c = this.form.controls;
    this.form.markAllAsTouched();
    if (!this.id() && c.etudiantId.value === null) {
      c.etudiantId.setErrors({ required: true });
    }
    if (c.dateDebut.value && c.dateFin.value && c.dateFin.value <= c.dateDebut.value) {
      c.dateFin.setErrors({ serveur: 'La date de fin doit être postérieure à la date de début' });
    } else {
      c.dateFin.updateValueAndValidity();
    }
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerStage(this.id() ?? null, this.form.getRawValue()).subscribe({
      next: (stage) => {
        this.notifications.succes(this.id() ? 'Stage modifié.' : 'Stage créé. Affectez maintenant un encadrant.');
        void this.router.navigate(['/admin/stages', stage.id]);
      },
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
