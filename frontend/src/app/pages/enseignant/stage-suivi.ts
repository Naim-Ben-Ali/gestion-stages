import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AuthService } from '../../core/auth.service';
import { EnseignantApi } from '../../core/enseignant.api';
import { messageErreur } from '../../core/erreurs';
import { Etape, Reunion } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';
import { Progression } from '../../shared/progression';
import { StageInfos } from '../../shared/stage-infos';
import { Statut } from '../../shared/statut';
import { LivrableResume, ObservationResume, ReunionResume } from '../../shared/suivi-lecture';
import { EtapeForm } from './etape-form';
import { ObservationForm } from './observation-form';
import { ReunionForm } from './reunion-form';

/** Formulaire ouvert sur la page : un seul à la fois. id = null pour une création. */
interface FormulaireOuvert {
  type: 'etape' | 'reunion' | 'observation' | 'decision' | 'compte-rendu';
  id: number | null;
}

@Component({
  selector: 'app-stage-suivi',
  imports: [
    DatePipe, EtapeForm, Etat, LivrableResume, ObservationForm, ObservationResume,
    Progression, ReunionForm, ReunionResume, RouterLink, StageInfos, Statut,
  ],
  template: `
    <p class="back"><a routerLink="/enseignant">← Retour au tableau de bord</a></p>
    <app-etat [ressource]="detail" />
    @if (detail.hasValue()) {
      @let d = detail.value();
      <div class="page-head"><h1>{{ d.stage.sujet }}</h1></div>
      <app-stage-infos [stage]="d.stage" />

      <section class="card">
        <div class="card-head">
          <h2>Étapes <span class="count">{{ d.etapes.length }}</span></h2>
          @if (etapesModifiables()) { <button type="button" class="btn btn-ghost btn-sm" (click)="ouvrir('etape')">Ajouter une étape</button> }
        </div>
        @if (estOuvert('etape')) {
          <app-etape-form [stageId]="d.stage.id" [ordreSuivant]="ordreSuivant()" (enregistre)="termine('Étape ajoutée.')" (annule)="fermer()" />
        }
        <ul class="list">
          @for (e of d.etapes; track e.id) {
            <li>
              <div class="card-head">
                <div><strong>{{ e.ordre }}. {{ e.titre }}</strong> <app-statut [code]="e.statut" /></div>
                <span class="actions">
                  @if (e.statut === 'DECLAREE' && d.stage.statut === 'EN_COURS') { <button type="button" class="btn btn-success btn-sm" (click)="ouvrir('decision', e.id)">Examiner</button> }
                  @if (etapesModifiables() && e.statut !== 'VALIDEE') { <button type="button" class="link-button" (click)="ouvrir('etape', e.id)">Modifier</button> }
                  @if (e.statut === 'A_FAIRE') { <button type="button" class="link-button link-danger" (click)="supprimerEtape(e)">Supprimer</button> }
                </span>
              </div>
              @if (e.dateEcheance) { <span class="small muted">Échéance : {{ e.dateEcheance | date: 'dd/MM/yyyy' }}</span> }
              @if (e.description) { <div class="multiligne">{{ e.description }}</div> }
              <app-progression [valeur]="e.avancement" />
              @if (e.commentaireEtudiant) { <div class="small multiligne"><strong>Étudiant :</strong> {{ e.commentaireEtudiant }}</div> }
              @if (e.commentaireEncadrant) { <div class="small multiligne"><strong>Vous :</strong> {{ e.commentaireEncadrant }}</div> }

              @if (estOuvert('etape', e.id)) {
                <app-etape-form [stageId]="d.stage.id" [etape]="e" (enregistre)="termine('Étape modifiée.')" (annule)="fermer()" />
              }
              @if (estOuvert('decision', e.id)) {
                <div class="form encart">
                  <label for="commentaire">Commentaire (obligatoire pour un rejet)</label>
                  <textarea #commentaire id="commentaire" rows="2" maxlength="1000"></textarea>
                  <div class="form-actions">
                    <button type="button" class="btn btn-success btn-sm" (click)="decider(e, 'valider', commentaire.value)">Valider</button>
                    <button type="button" class="btn btn-danger btn-sm" (click)="decider(e, 'rejeter', commentaire.value)">Rejeter</button>
                    <button type="button" class="btn btn-ghost btn-sm" (click)="fermer()">Annuler</button>
                  </div>
                </div>
              }
            </li>
          } @empty { <li class="empty">Aucune étape : ajoutez-en une pour démarrer le suivi.</li> }
        </ul>
      </section>

      <div class="grid-2">
        <section class="card">
          <div class="card-head">
            <h2>Réunions <span class="count">{{ d.reunions.length }}</span></h2>
            @if (d.stage.statut !== 'VALIDE') { <button type="button" class="btn btn-ghost btn-sm" (click)="ouvrir('reunion')">Planifier</button> }
          </div>
          @if (estOuvert('reunion')) {
            <app-reunion-form [stageId]="d.stage.id" (enregistre)="termine('Réunion planifiée.')" (annule)="fermer()" />
          }
          <ul class="list">
            @for (r of d.reunions; track r.id) {
              <li>
                <app-reunion-resume [reunion]="r" />
                <span class="actions">
                  <button type="button" class="link-button" (click)="ouvrir('reunion', r.id)">Modifier</button>
                  @if (estPassee(r)) { <button type="button" class="link-button" (click)="ouvrir('compte-rendu', r.id)">Compte rendu</button> }
                  @else { <button type="button" class="link-button link-danger" (click)="supprimerReunion(r)">Annuler la réunion</button> }
                </span>
                @if (estOuvert('reunion', r.id)) {
                  <app-reunion-form [stageId]="d.stage.id" [reunion]="r" (enregistre)="termine('Réunion modifiée.')" (annule)="fermer()" />
                }
                @if (estOuvert('compte-rendu', r.id)) {
                  <div class="form encart">
                    <label for="compteRendu">Compte rendu</label>
                    <textarea #cr id="compteRendu" rows="4" maxlength="2000" [value]="r.compteRendu ?? ''"></textarea>
                    <div class="form-actions">
                      <button type="button" class="btn btn-primary btn-sm" (click)="executer(api.saisirCompteRendu(r.id, cr.value), 'Compte rendu enregistré.')">Enregistrer</button>
                      <button type="button" class="btn btn-ghost btn-sm" (click)="fermer()">Fermer</button>
                    </div>
                  </div>
                }
              </li>
            } @empty { <li class="empty">Aucune réunion.</li> }
          </ul>
        </section>

        <section class="card">
          <div class="card-head">
            <h2>Observations <span class="count">{{ d.observations.length }}</span></h2>
            <button type="button" class="btn btn-ghost btn-sm" (click)="ouvrir('observation')">Ajouter</button>
          </div>
          @if (estOuvert('observation')) {
            <app-observation-form [stageId]="d.stage.id" [reunions]="d.reunions" (enregistre)="termine('Observation ajoutée.')" (annule)="fermer()" />
          }
          <ul class="list">
            @for (o of d.observations; track o.id) {
              <li>
                <app-observation-resume [observation]="o" />
                @if (o.auteurId === auth.utilisateur()?.id) {
                  <span class="actions">
                    <button type="button" class="link-button" (click)="ouvrir('observation', o.id)">Modifier</button>
                    <button type="button" class="link-button link-danger" (click)="supprimerObservation(o.id)">Supprimer</button>
                  </span>
                }
                @if (estOuvert('observation', o.id)) {
                  <app-observation-form [stageId]="d.stage.id" [observation]="o" (enregistre)="termine('Observation modifiée.')" (annule)="fermer()" />
                }
              </li>
            } @empty { <li class="empty">Aucune observation.</li> }
          </ul>
        </section>
      </div>
      <section class="card">
        <h2>Livrables <span class="count">{{ d.livrables.length }}</span></h2>
        <ul class="list">
          @for (x of d.livrables; track x.id) { <li><app-livrable-resume [livrable]="x" /></li> } @empty { <li class="empty">Aucun livrable déposé.</li> }
        </ul>
      </section>
    }
  `,
})
export class StageSuivi {
  protected readonly api = inject(EnseignantApi);
  protected readonly auth = inject(AuthService);
  private readonly notifications = inject(NotificationService);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly detail = rxResource({ params: () => this.id(), stream: ({ params }) => this.api.stage(params) });
  private readonly ouvert = signal<FormulaireOuvert | null>(null);

  protected readonly etapesModifiables = computed(
    () => this.detail.hasValue() && ['AFFECTE', 'EN_COURS'].includes(this.detail.value().stage.statut),
  );
  protected readonly ordreSuivant = computed(() =>
    this.detail.hasValue() ? Math.max(0, ...this.detail.value().etapes.map((e) => e.ordre)) + 1 : 1,
  );

  protected ouvrir(type: FormulaireOuvert['type'], id: number | null = null): void {
    this.ouvert.set({ type, id });
  }
  protected fermer(): void {
    this.ouvert.set(null);
  }
  protected estOuvert(type: FormulaireOuvert['type'], id: number | null = null): boolean {
    const o = this.ouvert();
    return o?.type === type && o.id === id;
  }
  protected estPassee(r: Reunion): boolean {
    return new Date(r.dateReunion).getTime() <= Date.now();
  }

  protected decider(e: Etape, decision: 'valider' | 'rejeter', commentaire: string): void {
    this.executer(
      this.api.deciderEtape(e.id, decision, commentaire),
      decision === 'valider' ? 'Étape validée.' : "Étape rejetée : l'étudiant doit la corriger.",
    );
  }
  protected supprimerEtape(e: Etape): void {
    if (confirm(`Supprimer l'étape « ${e.titre} » ?`)) {
      this.executer(this.api.supprimerEtape(e.id), 'Étape supprimée.');
    }
  }
  protected supprimerReunion(r: Reunion): void {
    if (confirm('Annuler cette réunion ?')) {
      this.executer(this.api.supprimerReunion(r.id), 'Réunion annulée.');
    }
  }
  protected supprimerObservation(id: number): void {
    if (confirm('Supprimer cette observation ?')) {
      this.executer(this.api.supprimerObservation(id), 'Observation supprimée.');
    }
  }

  protected executer(action: Observable<unknown>, succes: string): void {
    action.subscribe({
      next: () => this.termine(succes),
      error: (e) => this.notifications.erreur(messageErreur(e)),
    });
  }

  /** Après chaque action réussie : on recharge le stage pour afficher l'état réel du serveur. */
  protected termine(message: string): void {
    this.fermer();
    this.notifications.succes(message);
    this.detail.reload();
  }
}
