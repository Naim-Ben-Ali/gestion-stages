import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

import { Livrable, Observation, Reunion } from '../core/models';
import { EstLien } from './liens';
import { Statut } from './statut';

/** Listes en lecture seule utilisées par plusieurs pages. */

@Component({
  selector: 'app-reunion-resume',
  imports: [DatePipe, EstLien, Statut],
  template: `
    <strong>{{ reunion().dateReunion | date: 'dd/MM/yyyy à HH:mm' }}</strong> <app-statut [code]="reunion().mode" />
    @if (reunion().lieu; as lieu) {
      <div class="small">
        @if (lieu | estLien) { <a [href]="lieu" target="_blank" rel="noopener noreferrer">{{ lieu }}</a> } @else { {{ lieu }} }
      </div>
    }
    @if (reunion().ordreDuJour) { <div class="multiligne">{{ reunion().ordreDuJour }}</div> }
    @if (reunion().compteRendu) { <div class="small muted multiligne">Compte rendu : {{ reunion().compteRendu }}</div> }
  `,
})
export class ReunionResume {
  readonly reunion = input.required<Reunion>();
}

@Component({
  selector: 'app-observation-resume',
  imports: [DatePipe, Statut],
  template: `
    <app-statut [code]="observation().type" />
    <span class="small muted"> {{ observation().auteur }} · {{ observation().dateCreation | date: 'dd/MM/yyyy' }}</span>
    <div class="multiligne">{{ observation().contenu }}</div>
  `,
})
export class ObservationResume {
  readonly observation = input.required<Observation>();
}

@Component({
  selector: 'app-livrable-resume',
  imports: [DatePipe],
  template: `
    <a [href]="livrable().lien" target="_blank" rel="noopener noreferrer"><strong>{{ livrable().titre }}</strong></a>
    <span class="small muted"> déposé le {{ livrable().dateDepot | date: 'dd/MM/yyyy' }}
      @if (livrable().etape) { · étape « {{ livrable().etape }} » }
    </span>
    @if (livrable().description) { <div class="multiligne">{{ livrable().description }}</div> }
  `,
})
export class LivrableResume {
  readonly livrable = input.required<Livrable>();
}
