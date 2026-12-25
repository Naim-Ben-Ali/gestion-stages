import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../core/auth.service';
import { EnseignantApi } from '../../core/enseignant.api';
import { Etat } from '../../shared/etat';
import { Anneau, Kpi } from '../../shared/graphiques';
import { Icone } from '../../shared/icone';
import { Scene3d } from '../../shared/scene3d';
import { Statut } from '../../shared/statut';
import { joursRestants, salutation } from '../../shared/temps';

@Component({
  selector: 'app-enseignant-dashboard',
  imports: [Anneau, DatePipe, Etat, Icone, Kpi, RouterLink, Scene3d, Statut],
  template: `
    <section class="banniere">
      <app-scene3d mode="vague" />
      <div>
        <div class="banniere-kicker">Espace encadrant</div>
        <h1>{{ bonjour }}, {{ prenom() }}</h1>
        <p>
          @if (stages.hasValue()) { Vous encadrez {{ stages.value().length }} étudiant(s). }
          Suivez leurs étapes, validez leurs déclarations et préparez vos réunions.
        </p>
      </div>
      @if (aValider.hasValue() && aValider.value().length > 0) {
        <div class="banniere-actions">
          <a class="btn btn-gold" [routerLink]="['/enseignant/stages', aValider.value()[0].stageId]"><app-icone nom="valide" />Examiner la prochaine étape</a>
        </div>
      }
    </section>

    <div class="kpi-grid">
      <app-kpi class="apparait" icone="etudiant" libelle="Étudiants encadrés" [valeur]="stages.hasValue() ? stages.value().length : 0" [detail]="enCours() + ' stage(s) en cours'" />
      <app-kpi class="apparait apparait-2" icone="horloge" libelle="Étapes à valider" [ton]="nbAValider() > 0 ? 'gold' : 'green'"
               [valeur]="nbAValider()" [detail]="nbAValider() > 0 ? 'Déclarées par vos étudiants' : 'Tout est à jour'" />
      <app-kpi class="apparait apparait-3" icone="reunion" libelle="Réunions à venir" ton="green" [valeur]="reunions.hasValue() ? reunions.value().length : 0" [detail]="prochaine()" />
      <app-kpi class="apparait apparait-4" icone="tendance" libelle="Avancement moyen" [valeur]="avancementMoyen()" suffixe="%" [detail]="'Sur ' + (stages.hasValue() ? stages.value().length : 0) + ' stage(s)'" />
    </div>

    <section class="card apparait">
      <div class="card-head"><h2><app-icone nom="utilisateurs" />Mes étudiants</h2><span class="count">{{ stages.hasValue() ? stages.value().length : 0 }}</span></div>
      <p class="card-sub">Cliquez sur une carte pour ouvrir le suivi du stage.</p>
      <app-etat [ressource]="stages" />
      @if (stages.hasValue()) {
        <div class="suivi-cartes">
          @for (s of stages.value(); track s.id) {
            <a class="suivi-carte" [routerLink]="['/enseignant/stages', s.id]">
              <app-anneau [valeur]="s.avancementGlobal" [taille]="76" [epaisseur]="11" />
              <div>
                <h3>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</h3>
                <div class="meta">{{ s.sujet }}</div>
                <div class="meta"><app-icone nom="entreprise" [taille]="13" /> {{ s.entreprise.nom }}</div>
              </div>
              <div class="pied">
                <app-statut [code]="s.statut" />
                @let j = jours(s.dateFin);
                <span [class.field-error]="j < 0 && s.statut === 'EN_COURS'">
                  @if (s.statut === 'VALIDE' || s.statut === 'TERMINE') { Fin le {{ s.dateFin | date: 'dd/MM/yyyy' }} }
                  @else if (j < 0) { En retard de {{ -j }} j }
                  @else { J-{{ j }} · {{ s.dateFin | date: 'dd MMM' }} }
                </span>
              </div>
            </a>
          } @empty { <p class="empty">Aucun stage ne vous est affecté.</p> }
        </div>
      }
    </section>

    <div class="grid-2">
      <section class="card apparait">
        <h2><app-icone nom="valide" />Étapes à valider</h2>
        <p class="card-sub">Déclarées à 100 % par l'étudiant, en attente de votre décision.</p>
        <app-etat [ressource]="aValider" />
        @if (aValider.hasValue()) {
          <ul class="alertes">
            @for (e of aValider.value(); track e.id) {
              <li><a class="ton-gold" [routerLink]="['/enseignant/stages', e.stageId]">
                <span class="ic"><app-icone nom="drapeau" /></span>
                <span class="txt"><strong>{{ e.ordre }}. {{ e.titre }}</strong><span>{{ e.etudiant }} · {{ e.stageSujet }}</span></span>
                <app-icone nom="chevron" /></a></li>
            } @empty { <li><div class="ton-green"><span class="ic"><app-icone nom="check" /></span><span class="txt"><strong>Rien à valider</strong><span>Toutes les déclarations ont été traitées.</span></span></div></li> }
          </ul>
        }
      </section>

      <section class="card apparait apparait-2">
        <h2><app-icone nom="calendrier" />Agenda des réunions</h2>
        <p class="card-sub">Vos prochaines réunions de suivi.</p>
        <app-etat [ressource]="reunions" />
        @if (reunions.hasValue()) {
          <ul class="agenda">
            @for (r of reunions.value(); track r.id) {
              <li>
                <div class="date-tuile"><span class="mois">{{ r.dateReunion | date: 'MMM' }}</span><span class="jour">{{ r.dateReunion | date: 'dd' }}</span></div>
                <div>
                  <a [routerLink]="['/enseignant/stages', r.stageId]"><strong>{{ r.etudiant }}</strong></a> <app-statut [code]="r.mode" />
                  <div class="small muted">{{ r.dateReunion | date: 'EEEE à HH:mm' }} @if (r.lieu) { · {{ r.lieu }} }</div>
                  @if (r.ordreDuJour) { <div class="small multiligne">{{ r.ordreDuJour }}</div> }
                </div>
              </li>
            } @empty { <li class="empty" style="display:block">Aucune réunion prévue.</li> }
          </ul>
        }
      </section>
    </div>
  `,
})
export class EnseignantDashboard {
  private readonly api = inject(EnseignantApi);
  private readonly auth = inject(AuthService);

  protected readonly stages = rxResource({ stream: () => this.api.stages() });
  protected readonly aValider = rxResource({ stream: () => this.api.etapesAValider() });
  protected readonly reunions = rxResource({ stream: () => this.api.prochainesReunions() });

  protected readonly bonjour = salutation();
  protected readonly jours = joursRestants;
  protected readonly prenom = computed(() => this.auth.utilisateur()?.prenom ?? '');
  protected readonly nbAValider = computed(() => (this.aValider.hasValue() ? this.aValider.value().length : 0));
  protected readonly enCours = computed(() => (this.stages.hasValue() ? this.stages.value().filter((s) => s.statut === 'EN_COURS').length : 0));
  protected readonly avancementMoyen = computed(() => {
    if (!this.stages.hasValue() || this.stages.value().length === 0) return 0;
    const l = this.stages.value();
    return Math.round(l.reduce((s, x) => s + x.avancementGlobal, 0) / l.length);
  });
  protected readonly prochaine = computed(() => {
    if (!this.reunions.hasValue() || this.reunions.value().length === 0) return 'Aucune réunion planifiée';
    const d = new Date(this.reunions.value()[0].dateReunion);
    return 'Prochaine : ' + d.toLocaleDateString('fr-FR', { weekday: 'short', day: 'numeric', month: 'short' });
  });
}
