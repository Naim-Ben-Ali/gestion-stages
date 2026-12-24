import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { EnseignantApi } from '../../core/enseignant.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { ModeReunion, Reunion } from '../../core/models';

/** Planifier ou modifier une réunion de suivi. */
@Component({
  selector: 'app-reunion-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="form encart" [formGroup]="form" (ngSubmit)="valider()">
      @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
      <label for="reunion-dateReunion">Date et heure *</label>
      <input id="reunion-dateReunion" type="datetime-local" formControlName="dateReunion" />
      @if (champ(form.controls.dateReunion); as m) { <span class="field-error">{{ m }}</span> }
      <label for="reunion-mode">Mode *</label>
      <select id="reunion-mode" formControlName="mode"><option value="PRESENTIEL">Présentiel</option><option value="EN_LIGNE">En ligne</option></select>
      @if (champ(form.controls.mode); as m) { <span class="field-error">{{ m }}</span> }
      <label for="reunion-lieu">Salle ou lien de visioconférence</label>
      <input id="reunion-lieu" type="text" formControlName="lieu" />
      @if (champ(form.controls.lieu); as m) { <span class="field-error">{{ m }}</span> }
      <label for="reunion-ordreDuJour">Ordre du jour</label>
      <textarea id="reunion-ordreDuJour" rows="3" formControlName="ordreDuJour"></textarea>
      @if (champ(form.controls.ordreDuJour); as m) { <span class="field-error">{{ m }}</span> }
      <div class="form-actions">
        <button class="btn btn-primary btn-sm" [disabled]="envoi()">Enregistrer</button>
        <button type="button" class="btn btn-ghost btn-sm" (click)="annule.emit()">Annuler</button>
      </div>
    </form>
  `,
})
export class ReunionForm implements OnInit {
  private readonly api = inject(EnseignantApi);

  readonly stageId = input.required<number>();
  readonly reunion = input<Reunion | null>(null);
  readonly enregistre = output<void>();
  readonly annule = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    dateReunion: ['', Validators.required],
    mode: ['PRESENTIEL' as ModeReunion, Validators.required],
    lieu: ['', Validators.maxLength(255)],
    ordreDuJour: ['', Validators.maxLength(1000)],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  ngOnInit(): void {
    const r = this.reunion();
    if (!r) return;
    this.form.setValue({
      dateReunion: r.dateReunion.slice(0, 16), // datetime-local s'arrête aux minutes
      mode: r.mode,
      lieu: r.lieu ?? '',
      ordreDuJour: r.ordreDuJour ?? '',
    });
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerReunion(this.stageId(), this.reunion()?.id ?? null, this.form.getRawValue()).subscribe({
      next: () => this.enregistre.emit(),
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
