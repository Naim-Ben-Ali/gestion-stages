import { DecimalPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { AdminApi } from '../../core/admin.api';
import { StatutStage } from '../../core/models';
import { Etat } from '../../shared/etat';
import { Statut } from '../../shared/statut';

@Component({
  selector: 'app-admin-dashboard',
  imports: [DecimalPipe, Etat, RouterLink, Statut],
  template: `
    <div class="page-head"><h1>Tableau de bord</h1></div>
    <app-etat [ressource]="stats" />
    @if (stats.hasValue()) {
      @let s = stats.value();
      <div class="stat-grid">
        <div class="stat"><span class="stat-value">{{ s.totalStages }}</span><span class="stat-label">Stages</span></div>
        <div class="stat"><span class="stat-value">{{ s.totalEtudiants }}</span><span class="stat-label">Étudiants, dont {{ s.etudiantsSansStageActif }} sans stage actif</span></div>
        <div class="stat"><span class="stat-value">{{ s.totalEnseignants }}</span><span class="stat-label">Enseignants</span></div>
        <div class="stat"><span class="stat-value">{{ s.totalEntreprises }}</span><span class="stat-label">Entreprises</span></div>
        <div class="stat"><span class="stat-value">{{ s.avancementMoyen | number: '1.0-1' }} %</span><span class="stat-label">Avancement moyen des étapes</span></div>
        <div class="stat"><span class="stat-value">{{ s.etapesEnAttenteValidation }}</span><span class="stat-label">Étapes à valider par les encadrants</span></div>
        <a class="stat" [class.stat-warn]="s.stagesSansEncadrant > 0" routerLink="/admin/stages" [queryParams]="{ filtre: 'SANS_ENCADRANT' }">
          <span class="stat-value">{{ s.stagesSansEncadrant }}</span><span class="stat-label">Stages sans encadrant</span>
        </a>
      </div>

      <section class="card">
        <h2>Stages par statut</h2>
        <table class="table">
          <tbody>
            @for (statut of statuts; track statut) {
              <tr>
                <td class="col-libelle"><app-statut [code]="statut" /></td>
                <td><div class="barre" [style.width.%]="part(s.stagesParStatut[statut], s.totalStages)"></div></td>
                <td class="num">{{ s.stagesParStatut[statut] }}</td>
              </tr>
            }
          </tbody>
        </table>
      </section>

      <div class="grid-2">
        @for (bloc of [{ titre: 'Stages par entreprise', lignes: s.stagesParEntreprise }, { titre: 'Stages par encadrant', lignes: s.stagesParEncadrant }]; track bloc.titre) {
          <section class="card">
            <h2>{{ bloc.titre }}</h2>
            <table class="table">
              <tbody>
                @for (l of bloc.lignes; track $index) {
                  <tr><td>{{ l.libelle }}</td><td class="num">{{ l.total }}</td></tr>
                } @empty { <tr><td class="empty">Aucun stage.</td></tr> }
              </tbody>
            </table>
          </section>
        }
      </div>
    }
  `,
})
export class AdminDashboard {
  private readonly api = inject(AdminApi);
  protected readonly stats = rxResource({ stream: () => this.api.statistiques() });
  protected readonly statuts: StatutStage[] = ['AFFECTE', 'EN_COURS', 'TERMINE', 'VALIDE'];

  protected part(valeur: number, total: number): number {
    return total === 0 ? 0 : (valeur / total) * 100;
  }
}
