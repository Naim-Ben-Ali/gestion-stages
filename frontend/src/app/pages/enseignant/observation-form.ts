import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { EnseignantApi } from '../../core/enseignant.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { Observation, Reunion, TypeObservation } from '../../core/models';

/** Ajouter ou modifier une observation ou une recommandation. */
@Component({
  selector: 'app-observation-form',
  imports: [DatePipe, ReactiveFormsModule],
  template: `
    <form class="form encart" [formGroup]="form" (ngSubmit)="valider()">
      @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
      <label for="obs-type">Type *</label>
      <select id="obs-type" formControlName="type"><option value="OBSERVATION">Observation</option><option value="RECOMMANDATION">Recommandation</option></select>
      @if (champ(form.controls.type); as m) { <span class="field-error">{{ m }}</span> }
      <label for="obs-contenu">Contenu *</label>
      <textarea id="obs-contenu" rows="3" formControlName="contenu"></textarea>
      @if (champ(form.controls.contenu); as m) { <span class="field-error">{{ m }}</span> }
      @if (!observation() && reunions().length) {
        <label for="obs-reunionId">Réunion liée (facultatif)</label>
        <select id="obs-reunionId" formControlName="reunionId">
          <option [ngValue]="null">Aucune</option>
          @for (r of reunions(); track r.id) { <option [ngValue]="r.id">{{ r.dateReunion | date: 'dd/MM/yyyy HH:mm' }}</option> }
        </select>
      }
      <div class="form-actions">
        <button class="btn btn-primary btn-sm" [disabled]="envoi()">Enregistrer</button>
        <button type="button" class="btn btn-ghost btn-sm" (click)="annule.emit()">Annuler</button>
      </div>
    </form>
  `,
})
export class ObservationForm implements OnInit {
  private readonly api = inject(EnseignantApi);

  readonly stageId = input.required<number>();
  readonly observation = input<Observation | null>(null);
  readonly reunions = input<Reunion[]>([]);
  readonly enregistre = output<void>();
  readonly annule = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    type: ['OBSERVATION' as TypeObservation, Validators.required],
    contenu: ['', [Validators.required, Validators.maxLength(2000)]],
    reunionId: new FormControl<number | null>(null),
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  ngOnInit(): void {
    const o = this.observation();
    if (o) {
      this.form.setValue({ type: o.type, contenu: o.contenu, reunionId: o.reunionId });
    }
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerObservation(this.stageId(), this.observation()?.id ?? null, this.form.getRawValue()).subscribe({
      next: () => this.enregistre.emit(),
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
