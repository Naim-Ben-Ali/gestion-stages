import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { EnseignantApi } from '../../core/enseignant.api';
import { Etat } from '../../shared/etat';
import { Progression } from '../../shared/progression';
import { Statut } from '../../shared/statut';
import { ReunionResume } from '../../shared/suivi-lecture';

@Component({
  selector: 'app-enseignant-dashboard',
  imports: [DatePipe, Etat, Progression, ReunionResume, RouterLink, Statut],
  template: `
    <div class="page-head"><h1>Mes étudiants encadrés</h1></div>

    <section class="card defilement">
      <h2>Stages</h2>
      <app-etat [ressource]="stages" />
      @if (stages.hasValue()) {
        <table class="table">
          <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Fin</th><th>Avancement</th><th>Statut</th></tr></thead>
          <tbody>
            @for (s of stages.value(); track s.id) {
              <tr>
                <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}<br /><span class="small muted">{{ s.etudiant.filiere }}</span></td>
                <td><a [routerLink]="['/enseignant/stages', s.id]">{{ s.sujet }}</a></td>
                <td>{{ s.entreprise.nom }}</td>
                <td class="nowrap">{{ s.dateFin | date: 'dd/MM/yyyy' }}</td>
                <td><app-progression [valeur]="s.avancementGlobal" /></td>
                <td><app-statut [code]="s.statut" /></td>
              </tr>
            } @empty { <tr><td colspan="6" class="empty">Aucun stage ne vous est affecté.</td></tr> }
          </tbody>
        </table>
      }
    </section>

    <div class="grid-2">
      <section class="card">
        <h2>Étapes à valider</h2>
        <app-etat [ressource]="aValider" />
        @if (aValider.hasValue()) {
          <ul class="list">
            @for (e of aValider.value(); track e.id) {
              <li><a [routerLink]="['/enseignant/stages', e.stageId]"><strong>{{ e.titre }}</strong></a><br /><span class="small muted">{{ e.etudiant }} · {{ e.stageSujet }}</span></li>
            } @empty { <li class="empty">Rien à valider pour le moment.</li> }
          </ul>
        }
      </section>
      <section class="card">
        <h2>Prochaines réunions</h2>
        <app-etat [ressource]="reunions" />
        @if (reunions.hasValue()) {
          <ul class="list">
            @for (r of reunions.value(); track r.id) {
              <li><a [routerLink]="['/enseignant/stages', r.stageId]">{{ r.etudiant }}</a><br /><app-reunion-resume [reunion]="r" /></li>
            } @empty { <li class="empty">Aucune réunion prévue.</li> }
          </ul>
        }
      </section>
    </div>
  `,
})
export class EnseignantDashboard {
  private readonly api = inject(EnseignantApi);
  protected readonly stages = rxResource({ stream: () => this.api.stages() });
  protected readonly aValider = rxResource({ stream: () => this.api.etapesAValider() });
  protected readonly reunions = rxResource({ stream: () => this.api.prochainesReunions() });
}
