import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { EtudiantApi } from '../../core/etudiant.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { Etape } from '../../core/models';

/** Déclarer l'avancement d'une étape (100 % = terminée, à valider par l'encadrant). */
@Component({
  selector: 'app-avancement-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="form encart" [formGroup]="form" (ngSubmit)="valider()">
      @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
      <label for="avancement">Avancement : {{ form.controls.avancement.value }} %</label>
      <input id="avancement" type="range" min="0" max="100" step="5" formControlName="avancement" />
      <span class="field-help">À 100 %, l'étape est envoyée à votre encadrant pour validation.</span>
      <label for="commentaire">Commentaire</label>
      <textarea id="commentaire" rows="3" formControlName="commentaire"></textarea>
      @if (champ(form.controls.commentaire); as m) { <span class="field-error">{{ m }}</span> }
      <div class="form-actions">
        <button class="btn btn-primary btn-sm" [disabled]="envoi()">Enregistrer</button>
        <button type="button" class="btn btn-ghost btn-sm" (click)="annule.emit()">Annuler</button>
      </div>
    </form>
  `,
})
export class AvancementForm implements OnInit {
  private readonly api = inject(EtudiantApi);

  readonly etape = input.required<Etape>();
  readonly enregistre = output<void>();
  readonly annule = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    avancement: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    commentaire: ['', Validators.maxLength(1000)],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  ngOnInit(): void {
    this.form.setValue({
      avancement: this.etape().avancement,
      commentaire: this.etape().commentaireEtudiant ?? '',
    });
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    const { avancement, commentaire } = this.form.getRawValue();
    this.api.declarerAvancement(this.etape().id, avancement, commentaire).subscribe({
      next: () => this.enregistre.emit(),
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
