import { Component, input } from '@angular/core';

/** Barre de progression de 0 à 100. */
@Component({
  selector: 'app-progression',
  template: `
    <div class="progress" [class.progress-complet]="valeur() === 100" role="progressbar" aria-label="Avancement" aria-valuemin="0" aria-valuemax="100" [attr.aria-valuenow]="valeur()">
      <div class="progress-bar" [style.width.%]="valeur()"></div>
    </div>
    <span class="small muted">{{ valeur() }} %</span>
  `,
})
export class Progression {
  readonly valeur = input.required<number>();
}
