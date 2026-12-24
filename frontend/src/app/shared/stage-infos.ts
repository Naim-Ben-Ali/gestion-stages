import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

import { Stage } from '../core/models';
import { Progression } from './progression';
import { Statut } from './statut';

/** Carte d'informations d'un stage, commune aux trois rôles. */
@Component({
  selector: 'app-stage-infos',
  imports: [DatePipe, Progression, Statut],
  template: `
    <section class="card">
      <div class="card-head">
        <h2>Informations du stage</h2>
        <app-statut [code]="stage().statut" />
      </div>
      @if (stage().description) {
        <p class="multiligne">{{ stage().description }}</p>
      }
      <dl class="details">
        <div><dt>Étudiant</dt><dd>{{ stage().etudiant.prenom }} {{ stage().etudiant.nom }}<br /><span class="small muted">{{ stage().etudiant.matricule }} · {{ stage().etudiant.email }}</span></dd></div>
        <div><dt>Entreprise</dt><dd>{{ stage().entreprise.nom }}
          @if (stage().entreprise.tuteurEntreprise) { <br /><span class="small muted">Tuteur : {{ stage().entreprise.tuteurEntreprise }}</span> }
        </dd></div>
        <div><dt>Encadrant</dt><dd>
          @if (stage().encadrant; as e) { {{ e.prenom }} {{ e.nom }}<br /><span class="small muted">{{ e.email }}</span> }
          @else { <span class="muted">Pas encore affecté</span> }
        </dd></div>
        <div><dt>Période</dt><dd>{{ stage().dateDebut | date: 'dd/MM/yyyy' }} → {{ stage().dateFin | date: 'dd/MM/yyyy' }}</dd></div>
        <div><dt>Avancement global</dt><dd><app-progression [valeur]="stage().avancementGlobal" /></dd></div>
      </dl>
    </section>
  `,
})
export class StageInfos {
  readonly stage = input.required<Stage>();
}
