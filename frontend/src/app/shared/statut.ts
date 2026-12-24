import { Component, computed, input } from '@angular/core';

import { ModeReunion, StatutEtape, StatutStage, TypeObservation } from '../core/models';

type Code = StatutStage | StatutEtape | TypeObservation | ModeReunion;

const LIBELLES: Record<Code, string> = {
  AFFECTE: 'Affecté',
  EN_COURS: 'En cours',
  TERMINE: 'Terminé',
  VALIDE: 'Validé',
  A_FAIRE: 'À faire',
  DECLAREE: 'À valider',
  VALIDEE: 'Validée',
  REJETEE: 'Rejetée',
  OBSERVATION: 'Observation',
  RECOMMANDATION: 'Recommandation',
  PRESENTIEL: 'Présentiel',
  EN_LIGNE: 'En ligne',
};

export function libelle(code: Code): string {
  return LIBELLES[code];
}

/** Badge coloré : <app-statut [code]="stage.statut" /> */
@Component({
  selector: 'app-statut',
  template: `<span class="badge" [class]="classe()">{{ texte() }}</span>`,
})
export class Statut {
  readonly code = input.required<Code>();
  protected readonly texte = computed(() => LIBELLES[this.code()]);
  protected readonly classe = computed(() => 'badge-' + this.code().toLowerCase());
}
