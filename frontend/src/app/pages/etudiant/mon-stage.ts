import { DatePipe } from '@angular/common';
import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { messageErreur } from '../../core/erreurs';
import { EtudiantApi } from '../../core/etudiant.api';
import { Livrable } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';
import { Anneau, Kpi } from '../../shared/graphiques';
import { Icone } from '../../shared/icone';
import { Scene3d } from '../../shared/scene3d';
import { joursRestants } from '../../shared/temps';
import { Progression } from '../../shared/progression';
import { StageInfos } from '../../shared/stage-infos';
import { Statut } from '../../shared/statut';
import { LivrableResume, ObservationResume, ReunionResume } from '../../shared/suivi-lecture';
import { AvancementForm } from './avancement-form';
import { LivrableForm } from './livrable-form';

interface FormulaireOuvert {
  type: 'avancement' | 'livrable';
  id: number | null;
}

@Component({
  selector: 'app-mon-stage',
  imports: [
    Anneau, AvancementForm, DatePipe, Etat, Icone, Kpi, LivrableForm, LivrableResume, ObservationResume,
    Progression, ReunionResume, Scene3d, StageInfos, Statut,
  ],
  template: `
    <app-etat [ressource]="stages" />
    @if (stages.hasValue() && stages.value().length === 0) {
      <div class="card center">
        <h1>Aucun stage</h1>
        <p class="muted">Aucun stage ne vous est encore affecté. Il apparaîtra ici dès que l'administration l'aura créé.</p>
      </div>
    }
    @if (stages.hasValue() && stages.value().length > 1) {
      <div class="search-form">
        <label for="choix">Stage affiché</label>
        <select id="choix" #choix (change)="stageId.set(+choix.value)">
          @for (s of stages.value(); track s.id) { <option [value]="s.id" [selected]="s.id === stageId()">{{ s.sujet }}</option> }
        </select>
      </div>
    }

    <app-etat [ressource]="detail" />
    @if (detail.hasValue()) {
      @let d = detail.value();
      <section class="banniere">
        <app-scene3d mode="vague" />
        <div>
          <div class="banniere-kicker">Mon stage · {{ d.stage.entreprise.nom }}</div>
          <h1>{{ d.stage.sujet }}</h1>
          <p>
            @if (d.stage.encadrant; as e) { Encadré par {{ e.prenom }} {{ e.nom }} · } @else { Encadrant pas encore affecté · }
            du {{ d.stage.dateDebut | date: 'd MMM y' }} au {{ d.stage.dateFin | date: 'd MMM y' }}
          </p>
        </div>
        <app-anneau [valeur]="d.stage.avancementGlobal" [taille]="120" [epaisseur]="11" [clair]="true" libelle="avancement" />
      </section>

      @let r = resume();
      <div class="kpi-grid">
        <app-kpi class="apparait" icone="valide" libelle="Étapes validées" [valeur]="r.validees" [suffixe]="' / ' + r.total" ton="green" [detail]="r.aValider + ' en attente de validation'" />
        <app-kpi class="apparait apparait-2" icone="horloge" libelle="Jours restants" [valeur]="r.jours < 0 ? 0 : r.jours" [ton]="r.jours < 15 ? 'red' : 'blue'"
                 [detail]="r.jours < 0 ? 'Date de fin dépassée' : 'Fin le ' + (d.stage.dateFin | date: 'dd/MM/yyyy')" />
        <app-kpi class="apparait apparait-3" icone="fichier" libelle="Livrables" [valeur]="d.livrables.length" ton="gold" detail="Documents déposés" />
        <app-kpi class="apparait apparait-4" icone="calendrier" libelle="Réunions" [valeur]="d.reunions.length" [detail]="r.prochaine" />
      </div>

      <app-stage-infos [stage]="d.stage" />

      <section class="card">
        <h2><app-icone nom="cible" />Étapes du stage <span class="count">{{ d.etapes.length }}</span></h2>
        <ul class="frise">
          @for (e of d.etapes; track e.id) {
            <li>
              <span class="puce" [class]="'puce puce-' + e.statut.toLowerCase()">
                @if (e.statut === 'VALIDEE') { <app-icone nom="check" [taille]="16" /> } @else { {{ e.ordre }} }
              </span>
              <div class="contenu">
              <div class="card-head">
                <div><strong>{{ e.ordre }}. {{ e.titre }}</strong> <app-statut [code]="e.statut" /></div>
                @if (d.stage.statut === 'EN_COURS' && e.statut !== 'VALIDEE') {
                  <button type="button" class="btn btn-ghost btn-sm" (click)="ouvrir('avancement', e.id)">Déclarer l'avancement</button>
                }
              </div>
              @if (e.dateEcheance) { <span class="small muted">Échéance : {{ e.dateEcheance | date: 'dd/MM/yyyy' }}</span> }
              @if (e.description) { <div class="multiligne">{{ e.description }}</div> }
              <app-progression [valeur]="e.avancement" />
              @if (e.commentaireEtudiant) { <div class="small multiligne"><strong>Vous :</strong> {{ e.commentaireEtudiant }}</div> }
              @if (e.commentaireEncadrant) {
                <div class="small multiligne" [class.field-error]="e.statut === 'REJETEE'"><strong>Encadrant :</strong> {{ e.commentaireEncadrant }}</div>
              }
              @if (estOuvert('avancement', e.id)) {
                <app-avancement-form [etape]="e" (enregistre)="termine('Avancement enregistré.')" (annule)="fermer()" />
              }
              </div>
            </li>
          } @empty { <li class="empty" style="padding-left:0">Votre encadrant n'a pas encore défini d'étape.</li> }
        </ul>
      </section>

      <section class="card">
        <div class="card-head">
          <h2><app-icone nom="fichier" />Livrables <span class="count">{{ d.livrables.length }}</span></h2>
          @if (livrablesModifiables()) { <button type="button" class="btn btn-primary btn-sm" (click)="ouvrir('livrable')">Déposer un livrable</button> }
        </div>
        @if (estOuvert('livrable')) {
          <app-livrable-form [stageId]="d.stage.id" [etapes]="d.etapes" (enregistre)="termine('Livrable déposé.')" (annule)="fermer()" />
        }
        <ul class="list">
          @for (l of d.livrables; track l.id) {
            <li>
              <app-livrable-resume [livrable]="l" />
              @if (livrablesModifiables()) {
                <span class="actions">
                  <button type="button" class="link-button" (click)="ouvrir('livrable', l.id)">Modifier</button>
                  <button type="button" class="link-button link-danger" (click)="supprimer(l)">Supprimer</button>
                </span>
              }
              @if (estOuvert('livrable', l.id)) {
                <app-livrable-form [stageId]="d.stage.id" [livrable]="l" (enregistre)="termine('Livrable modifié.')" (annule)="fermer()" />
              }
            </li>
          } @empty { <li class="empty">Aucun livrable déposé.</li> }
        </ul>
      </section>

      <div class="grid-2">
        <section class="card">
          <h2><app-icone nom="etincelle" />Observations de l'encadrant <span class="count">{{ d.observations.length }}</span></h2>
          <ul class="list">
            @for (x of d.observations; track x.id) { <li><app-observation-resume [observation]="x" /></li> } @empty { <li class="empty">Aucune observation.</li> }
          </ul>
        </section>
        <section class="card">
          <h2><app-icone nom="reunion" />Réunions <span class="count">{{ d.reunions.length }}</span></h2>
          <ul class="list">
            @for (x of d.reunions; track x.id) { <li><app-reunion-resume [reunion]="x" /></li> } @empty { <li class="empty">Aucune réunion.</li> }
          </ul>
        </section>
      </div>
    }
  `,
})
export class MonStage {
  private readonly api = inject(EtudiantApi);
  private readonly notifications = inject(NotificationService);

  protected readonly stages = rxResource({ stream: () => this.api.stages() });

  /** Par défaut le stage actif, sinon le plus récent ; l'étudiant peut ensuite en choisir un autre. */
  protected readonly stageId = linkedSignal(() => {
    if (!this.stages.hasValue()) return undefined;
    const liste = this.stages.value();
    return (liste.find((s) => s.statut === 'EN_COURS' || s.statut === 'AFFECTE') ?? liste[0])?.id;
  });
  protected readonly detail = rxResource({ params: () => this.stageId(), stream: ({ params }) => this.api.stage(params) });
  protected readonly livrablesModifiables = computed(
    () => this.detail.hasValue() && this.detail.value().stage.statut !== 'VALIDE',
  );
  /** Chiffres clés affichés en haut de la page. */
  protected readonly resume = computed(() => {
    const vide = { validees: 0, total: 0, aValider: 0, jours: 0, prochaine: 'Aucune réunion' };
    if (!this.detail.hasValue()) return vide;
    const d = this.detail.value();
    const maintenant = Date.now();
    const futures = d.reunions.filter((r) => new Date(r.dateReunion).getTime() >= maintenant)
      .sort((a, b) => a.dateReunion.localeCompare(b.dateReunion));
    return {
      validees: d.etapes.filter((e) => e.statut === 'VALIDEE').length,
      total: d.etapes.length,
      aValider: d.etapes.filter((e) => e.statut === 'DECLAREE').length,
      jours: joursRestants(d.stage.dateFin),
      prochaine: futures.length
        ? 'Prochaine : ' + new Date(futures[0].dateReunion).toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' })
        : 'Aucune réunion à venir',
    };
  });
  private readonly ouvert = signal<FormulaireOuvert | null>(null);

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

  protected supprimer(l: Livrable): void {
    if (!confirm(`Supprimer le livrable « ${l.titre} » ?`)) return;
    this.api.supprimerLivrable(l.id).subscribe({
      next: () => this.termine('Livrable supprimé.'),
      error: (e) => this.notifications.erreur(messageErreur(e)),
    });
  }

  protected termine(message: string): void {
    this.fermer();
    this.notifications.succes(message);
    this.detail.reload();
  }
}
