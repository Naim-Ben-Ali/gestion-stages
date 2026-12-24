import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { EtudiantApi } from '../../core/etudiant.api';
import { erreurChamp, reporterErreurs } from '../../core/erreurs';
import { Etape, Livrable } from '../../core/models';

/** Déposer ou modifier un livrable : un lien (GitHub, Drive…), pas un fichier. */
@Component({
  selector: 'app-livrable-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="form encart" [formGroup]="form" (ngSubmit)="valider()">
      @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
      <label for="livrable-titre">Titre *</label>
      <input id="livrable-titre" type="text" formControlName="titre" />
      @if (champ(form.controls.titre); as m) { <span class="field-error">{{ m }}</span> }
      <label for="livrable-lien">Lien *</label>
      <input id="livrable-lien" type="url" formControlName="lien" />
      @if (champ(form.controls.lien); as m) { <span class="field-error">{{ m }}</span> }
      <label for="livrable-description">Description</label>
      <textarea id="livrable-description" rows="3" formControlName="description"></textarea>
      @if (champ(form.controls.description); as m) { <span class="field-error">{{ m }}</span> }
      @if (!livrable()) {
        <label for="livrable-etapeId">Étape liée (facultatif)</label>
        <select id="livrable-etapeId" formControlName="etapeId">
          <option [ngValue]="null">Aucune</option>
          @for (e of etapes(); track e.id) { <option [ngValue]="e.id">{{ e.ordre }}. {{ e.titre }}</option> }
        </select>
      }
      <div class="form-actions">
        <button class="btn btn-primary btn-sm" [disabled]="envoi()">Enregistrer</button>
        <button type="button" class="btn btn-ghost btn-sm" (click)="annule.emit()">Annuler</button>
      </div>
    </form>
  `,
})
export class LivrableForm implements OnInit {
  private readonly api = inject(EtudiantApi);

  readonly stageId = input.required<number>();
  readonly livrable = input<Livrable | null>(null);
  readonly etapes = input<Etape[]>([]);
  readonly enregistre = output<void>();
  readonly annule = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    titre: ['', [Validators.required, Validators.maxLength(150)]],
    lien: ['', [Validators.required, Validators.maxLength(500), Validators.pattern(/^\s*https?:\/\/\S+\s*$/)]],
    description: ['', Validators.maxLength(1000)],
    etapeId: new FormControl<number | null>(null),
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly champ = erreurChamp;

  ngOnInit(): void {
    const l = this.livrable();
    if (l) {
      this.form.setValue({ titre: l.titre, lien: l.lien, description: l.description ?? '', etapeId: l.etapeId });
    }
  }

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    this.erreur.set(null);
    this.envoi.set(true);
    this.api.enregistrerLivrable(this.stageId(), this.livrable()?.id ?? null, this.form.getRawValue()).subscribe({
      next: () => this.enregistre.emit(),
      error: (e) => {
        this.erreur.set(reporterErreurs(this.form, e));
        this.envoi.set(false);
      },
    });
  }
}
