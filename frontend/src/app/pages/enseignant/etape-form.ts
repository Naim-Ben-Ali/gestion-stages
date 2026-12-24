import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { EnseignantApi } from '../../core/enseignant.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { Etape } from '../../core/models';

/** Ajouter ou modifier une étape du stage. */
@Component({
  selector: 'app-etape-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="form encart" [formGroup]="form" (ngSubmit)="valider()">
      @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
      <label for="etape-titre">Titre *</label>
      <input id="etape-titre" type="text" formControlName="titre" />
      @if (champ(form.controls.titre); as m) { <span class="field-error">{{ m }}</span> }
      <label for="etape-ordre">Ordre *</label>
      <input id="etape-ordre" type="number" formControlName="ordre" />
      @if (champ(form.controls.ordre); as m) { <span class="field-error">{{ m }}</span> }
      <label for="etape-dateEcheance">Échéance</label>
      <input id="etape-dateEcheance" type="date" formControlName="dateEcheance" />
      @if (champ(form.controls.dateEcheance); as m) { <span class="field-error">{{ m }}</span> }
      <label for="etape-description">Description</label>
      <textarea id="etape-description" rows="3" formControlName="description"></textarea>
      @if (champ(form.controls.description); as m) { <span class="field-error">{{ m }}</span> }
      <div class="form-actions">
        <button class="btn btn-primary btn-sm" [disabled]="envoi()">Enregistrer</button>
        <button type="button" class="btn btn-ghost btn-sm" (click)="annule.emit()">Annuler</button>
      </div>
    </form>
  `,
})
export class EtapeForm implements OnInit {
  private readonly api = inject(EnseignantApi);

  readonly stageId = input.required<number>();
  readonly etape = input<Etape | null>(null);
  /** Numéro proposé pour une nouvelle étape. */
  readonly ordreSuivant = input(1);
  readonly enregistre = output<void>();
  readonly annule = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    titre: ['', [Validators.required, Validators.maxLength(150)]],
    ordre: [1, [Validators.required, Validators.min(1)]],
    dateEcheance: [''],
    description: ['', Validators.maxLength(1000)],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  ngOnInit(): void {
    const e = this.etape();
    this.form.setValue({
      titre: e?.titre ?? '',
      ordre: e?.ordre ?? this.ordreSuivant(),
      dateEcheance: e?.dateEcheance ?? '',
      description: e?.description ?? '',
    });
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    const v = this.form.getRawValue();
    const requete = { ...v, dateEcheance: v.dateEcheance || null };
    this.api.enregistrerEtape(this.stageId(), this.etape()?.id ?? null, requete).subscribe({
      next: () => this.enregistre.emit(),
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
