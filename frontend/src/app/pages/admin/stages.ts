import { DatePipe } from '@angular/common';
import { Component, inject, input } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';

import { AdminApi } from '../../core/admin.api';
import { StatutStage } from '../../core/models';
import { Etat } from '../../shared/etat';
import { Progression } from '../../shared/progression';
import { Statut, libelle } from '../../shared/statut';

type Filtre = StatutStage | 'SANS_ENCADRANT' | '';

@Component({
  selector: 'app-stages',
  imports: [DatePipe, Etat, Progression, RouterLink, Statut],
  template: `
    <div class="page-head page-head-actions">
      <h1>Stages</h1>
      <a class="btn btn-primary" routerLink="/admin/stages/nouveau">Nouveau stage</a>
    </div>
    <div class="search-form">
      <label for="filtre">Afficher</label>
      <select id="filtre" #choix (change)="filtrer(choix.value)">
        <option value="" [selected]="!filtre()">Tous les stages</option>
        <option value="SANS_ENCADRANT" [selected]="filtre() === 'SANS_ENCADRANT'">Sans encadrant</option>
        @for (s of statuts; track s) { <option [value]="s" [selected]="filtre() === s">{{ libelle(s) }}</option> }
      </select>
    </div>
    <app-etat [ressource]="liste" />
    @if (liste.hasValue()) {
      <div class="card defilement">
        <table class="table">
          <thead><tr><th>Sujet</th><th>Étudiant</th><th>Entreprise</th><th>Encadrant</th><th>Période</th><th>Avancement</th><th>Statut</th></tr></thead>
          <tbody>
            @for (s of liste.value(); track s.id) {
              <tr>
                <td><a [routerLink]="['/admin/stages', s.id]">{{ s.sujet }}</a></td>
                <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
                <td>{{ s.entreprise.nom }}</td>
                <td>@if (s.encadrant; as e) { {{ e.prenom }} {{ e.nom }} } @else { <span class="muted">Non affecté</span> }</td>
                <td class="nowrap">{{ s.dateDebut | date: 'dd/MM/yy' }} → {{ s.dateFin | date: 'dd/MM/yy' }}</td>
                <td><app-progression [valeur]="s.avancementGlobal" /></td>
                <td><app-statut [code]="s.statut" /></td>
              </tr>
            } @empty { <tr><td colspan="7" class="empty">Aucun stage.</td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Stages {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);

  /** ?filtre=… : gardé dans l'URL pour que le bouton Retour du navigateur fonctionne. */
  readonly filtre = input<Filtre>();
  protected readonly liste = rxResource({
    params: () => this.filtre() ?? '',
    stream: ({ params }) => this.api.stages(params),
  });
  protected readonly statuts: StatutStage[] = ['AFFECTE', 'EN_COURS', 'TERMINE', 'VALIDE'];
  protected readonly libelle = libelle;

  protected filtrer(valeur: string): void {
    void this.router.navigate([], { queryParams: { filtre: valeur || null } });
  }
}
