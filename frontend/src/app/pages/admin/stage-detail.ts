import { Component, computed, inject, input, numberAttribute } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AdminApi } from '../../core/admin.api';
import { messageErreur } from '../../core/erreurs';
import { StatutStage } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';
import { Progression } from '../../shared/progression';
import { StageInfos } from '../../shared/stage-infos';
import { Statut, libelle } from '../../shared/statut';
import { LivrableResume, ObservationResume, ReunionResume } from '../../shared/suivi-lecture';

/** Le serveur n'accepte que d'avancer d'un cran ; AFFECTE → EN_COURS se fait en affectant un encadrant. */
const SUIVANT: Partial<Record<StatutStage, StatutStage>> = { EN_COURS: 'TERMINE', TERMINE: 'VALIDE' };

@Component({
  selector: 'app-admin-stage-detail',
  imports: [Etat, LivrableResume, ObservationResume, Progression, ReunionResume, RouterLink, StageInfos, Statut],
  template: `
    <p class="back"><a routerLink="/admin/stages">← Retour aux stages</a></p>
    <app-etat [ressource]="detail" />
    @if (detail.hasValue()) {
      @let d = detail.value();
      <div class="page-head page-head-actions">
        <h1>{{ d.stage.sujet }}</h1>
        <div class="form-actions sans-marge">
          @if (modifiable()) { <a class="btn btn-ghost" [routerLink]="['/admin/stages', d.stage.id, 'modifier']">Modifier</a> }
          @if (suivant(); as s) { <button type="button" class="btn btn-primary" (click)="avancer(s)">Passer à « {{ libelle(s) }} »</button> }
          @if (d.stage.statut === 'AFFECTE') { <button type="button" class="btn btn-danger" (click)="supprimer()">Supprimer</button> }
        </div>
      </div>
      <app-stage-infos [stage]="d.stage" />

      @if (modifiable()) {
        <section class="card">
          <h2>{{ d.stage.encadrant ? "Changer d'encadrant" : 'Affecter un encadrant' }}</h2>
          <div class="search-form sans-marge">
            <select #choix aria-label="Encadrant">
              <option value="">Choisir un enseignant…</option>
              @for (e of enseignants.value(); track e.id) {
                <option [value]="e.id" [selected]="e.id === d.stage.encadrant?.id">{{ e.prenom }} {{ e.nom }}{{ e.departement ? ' · ' + e.departement : '' }}</option>
              }
            </select>
            <button type="button" class="btn btn-primary" (click)="affecter(choix.value)">Affecter</button>
          </div>
        </section>
      }

      <div class="grid-2">
        <section class="card">
          <h2>Étapes <span class="count">{{ d.etapes.length }}</span></h2>
          <ul class="list">
            @for (e of d.etapes; track e.id) {
              <li>
                <strong>{{ e.ordre }}. {{ e.titre }}</strong> <app-statut [code]="e.statut" />
                <app-progression [valeur]="e.avancement" />
              </li>
            } @empty { <li class="empty">Aucune étape définie.</li> }
          </ul>
        </section>
        <section class="card">
          <h2>Réunions <span class="count">{{ d.reunions.length }}</span></h2>
          <ul class="list">
            @for (x of d.reunions; track x.id) { <li><app-reunion-resume [reunion]="x" /></li> } @empty { <li class="empty">Aucune réunion.</li> }
          </ul>
        </section>
        <section class="card">
          <h2>Observations <span class="count">{{ d.observations.length }}</span></h2>
          <ul class="list">
            @for (x of d.observations; track x.id) { <li><app-observation-resume [observation]="x" /></li> } @empty { <li class="empty">Aucune observation.</li> }
          </ul>
        </section>
        <section class="card">
          <h2>Livrables <span class="count">{{ d.livrables.length }}</span></h2>
          <ul class="list">
            @for (x of d.livrables; track x.id) { <li><app-livrable-resume [livrable]="x" /></li> } @empty { <li class="empty">Aucun livrable.</li> }
          </ul>
        </section>
      </div>
    }
  `,
})
export class AdminStageDetail {
  private readonly api = inject(AdminApi);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly detail = rxResource({ params: () => this.id(), stream: ({ params }) => this.api.stage(params) });
  protected readonly enseignants = rxResource({ stream: () => this.api.enseignantsActifs(), defaultValue: [] });
  private readonly statut = computed(() => (this.detail.hasValue() ? this.detail.value().stage.statut : null));
  protected readonly modifiable = computed(() => this.statut() === 'AFFECTE' || this.statut() === 'EN_COURS');
  protected readonly suivant = computed(() => {
    const s = this.statut();
    return s ? SUIVANT[s] : undefined;
  });
  protected readonly libelle = libelle;

  protected affecter(enseignantId: string): void {
    if (!enseignantId) {
      this.notifications.erreur('Choisissez un enseignant.');
      return;
    }
    this.executer(this.api.affecterEncadrant(this.id(), Number(enseignantId)), 'Encadrant affecté.');
  }

  protected avancer(statut: StatutStage): void {
    if (confirm(`Passer le stage à « ${libelle(statut)} » ? Ce changement est définitif.`)) {
      this.executer(this.api.changerStatutStage(this.id(), statut), 'Statut mis à jour.');
    }
  }

  protected supprimer(): void {
    if (!confirm('Supprimer ce stage ?')) return;
    this.api.supprimer('stages', this.id()).subscribe({
      next: () => {
        this.notifications.succes('Stage supprimé.');
        void this.router.navigateByUrl('/admin/stages');
      },
      error: (e) => this.notifications.erreur(messageErreur(e)),
    });
  }

  private executer(action: Observable<unknown>, succes: string): void {
    action.subscribe({
      next: () => {
        this.notifications.succes(succes);
        this.detail.reload();
      },
      error: (e) => this.notifications.erreur(messageErreur(e)),
    });
  }
}
