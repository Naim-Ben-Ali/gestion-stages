import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';

import { AdminApi } from '../../core/admin.api';
import { AuthService } from '../../core/auth.service';
import { Stage, StatutStage } from '../../core/models';
import { Etat } from '../../shared/etat';
import { Anneau, Barres, Donut, Kpi, Segment } from '../../shared/graphiques';
import { Icone } from '../../shared/icone';
import { Scene3d } from '../../shared/scene3d';
import { Statut, libelle } from '../../shared/statut';
import { joursRestants, salutation } from '../../shared/temps';

type Filtre = 'tous' | 'actifs' | 'avenir' | 'termines';

const COULEURS: Record<StatutStage, string> = {
  AFFECTE: '#8b97b3',
  EN_COURS: '#1e4b9a',
  TERMINE: '#c8a84b',
  VALIDE: '#13795b',
};

@Component({
  selector: 'app-admin-dashboard',
  imports: [Anneau, Barres, DatePipe, Donut, Etat, Icone, Kpi, RouterLink, Scene3d, Statut],
  template: `
    <section class="banniere">
      <app-scene3d mode="vague" />
      <div>
        <div class="banniere-kicker">Espace administrateur</div>
        <h1>{{ bonjour }}, {{ prenom() }}</h1>
        <p>Vue d'ensemble des stages de l'IIT : affectations, encadrement et avancement des étudiants.</p>
      </div>
      <div class="banniere-actions">
        <a class="btn btn-gold" routerLink="/admin/stages/nouveau"><app-icone nom="plus" />Nouveau stage</a>
        <a class="btn btn-ghost" routerLink="/admin/stages"><app-icone nom="liste" />Tous les stages</a>
      </div>
    </section>

    <app-etat [ressource]="stats" />
    @if (stats.hasValue()) {
      @let s = stats.value();
      <div class="kpi-grid">
        <app-kpi class="apparait" icone="mallette" libelle="Stages" [valeur]="s.totalStages" [detail]="s.stagesParStatut.EN_COURS + ' en cours actuellement'" lien="/admin/stages" />
        <app-kpi class="apparait apparait-2" icone="etudiant" libelle="Étudiants" [valeur]="s.totalEtudiants" ton="gold" [detail]="s.etudiantsSansStageActif + ' sans stage actif'" lien="/admin/etudiants" />
        <app-kpi class="apparait apparait-3" icone="utilisateurs" libelle="Encadrants" [valeur]="s.totalEnseignants" ton="green" [detail]="moyenneParEncadrant() + ' stages par encadrant en moyenne'" lien="/admin/enseignants" />
        <app-kpi class="apparait apparait-4" icone="entreprise" libelle="Entreprises" [valeur]="s.totalEntreprises" [detail]="entreprisesActives() + ' accueillent au moins un stage'" lien="/admin/entreprises" />
      </div>

      <div class="grid-main">
        <section class="card apparait">
          <div class="card-head"><h2><app-icone nom="cible" />Répartition des stages</h2><span class="count">{{ s.totalStages }}</span></div>
          <p class="card-sub">Survolez une part pour la mettre en avant.</p>
          <app-donut [segments]="segments()" titre="Stages par statut" unite="stages" />
        </section>

        <section class="card apparait apparait-2">
          <h2><app-icone nom="alerte" />À traiter</h2>
          <p class="card-sub">Points qui demandent une action.</p>
          <ul class="alertes">
            <li><a class="ton-red" routerLink="/admin/stages" [queryParams]="{ filtre: 'SANS_ENCADRANT' }">
              <span class="ic"><app-icone nom="enseignant" /></span>
              <span class="txt"><strong>Stages sans encadrant</strong><span>À affecter à un enseignant</span></span>
              <span class="nb">{{ s.stagesSansEncadrant }}</span></a></li>
            <li><div class="ton-gold">
              <span class="ic"><app-icone nom="horloge" /></span>
              <span class="txt"><strong>Étapes en attente</strong><span>Déclarées, à valider par les encadrants</span></span>
              <span class="nb">{{ s.etapesEnAttenteValidation }}</span></div></li>
            <li><a class="ton-blue" routerLink="/admin/etudiants">
              <span class="ic"><app-icone nom="etudiant" /></span>
              <span class="txt"><strong>Étudiants sans stage actif</strong><span>Aucun stage affecté ou en cours</span></span>
              <span class="nb">{{ s.etudiantsSansStageActif }}</span></a></li>
            <li><a class="ton-green" routerLink="/admin/stages" [queryParams]="{ filtre: 'TERMINE' }">
              <span class="ic"><app-icone nom="valide" /></span>
              <span class="txt"><strong>Stages terminés</strong><span>En attente de validation finale</span></span>
              <span class="nb">{{ s.stagesParStatut.TERMINE }}</span></a></li>
          </ul>
        </section>
      </div>

      <div class="grid-3">
        <section class="card apparait center">
          <h2 style="justify-content: center"><app-icone nom="tendance" />Avancement moyen</h2>
          <p class="card-sub">Moyenne de toutes les étapes des stages</p>
          <app-anneau [valeur]="s.avancementMoyen" [taille]="168" [epaisseur]="12" libelle="des étapes" />
          <div class="mini-stats">
            <div><strong>{{ s.stagesParStatut.EN_COURS }}</strong><span>En cours</span></div>
            <div><strong>{{ s.stagesParStatut.VALIDE }}</strong><span>Validés</span></div>
            <div><strong>{{ tauxValidation() }}%</strong><span>Taux</span></div>
          </div>
        </section>
        <section class="card apparait apparait-2">
          <h2><app-icone nom="entreprise" />Entreprises partenaires</h2>
          <p class="card-sub">Classement par nombre de stages</p>
          <app-barres [lignes]="s.stagesParEntreprise" vide="Aucun stage." />
        </section>
        <section class="card apparait apparait-3">
          <h2><app-icone nom="utilisateurs" />Charge des encadrants</h2>
          <p class="card-sub">Stages suivis par enseignant</p>
          <app-barres [lignes]="s.stagesParEncadrant" couleur="or" vide="Aucun encadrant affecté." />
        </section>
      </div>
    }

    <section class="card apparait">
      <div class="card-head">
        <h2><app-icone nom="calendrier" />Calendrier des stages</h2>
        <div class="onglets" role="tablist" aria-label="Filtrer le calendrier">
          @for (o of onglets; track o.code) {
            <button type="button" role="tab" [class.actif]="filtre() === o.code" [attr.aria-selected]="filtre() === o.code" (click)="filtre.set(o.code)">{{ o.libelle }}</button>
          }
        </div>
      </div>
      <app-etat [ressource]="stages" />
      @if (stages.hasValue()) {
        @let g = gantt();
        @if (g.lignes.length === 0) {
          <p class="empty">Aucun stage pour ce filtre.</p>
        } @else {
          <div class="gantt">
            <div class="gantt-axe">@for (m of g.mois; track m.pos) { @if (m.pos <= 94) { <span [style.left.%]="m.pos">{{ m.libelle }}</span> } }</div>
            @for (l of g.lignes; track l.stage.id) {
              <div class="gantt-ligne">
                <span class="lib" [title]="l.stage.sujet">{{ l.stage.etudiant.prenom }} {{ l.stage.etudiant.nom }}</span>
                <div class="gantt-piste">
                  @for (m of g.mois; track m.pos) { <i class="gantt-repere" [style.left.%]="m.pos"></i> }
                  <a class="gantt-barre" [class]="'gantt-barre st-' + l.stage.statut.toLowerCase()" [routerLink]="['/admin/stages', l.stage.id]"
                     [style.left.%]="l.debut" [style.width.%]="l.largeur" [title]="l.stage.sujet + ' — ' + l.stage.entreprise.nom">
                    {{ l.stage.avancementGlobal }}%
                  </a>
                  @if (g.auj !== null) { <span class="gantt-auj" [style.left.%]="g.auj"></span> }
                </div>
              </div>
            }
            @if (g.auj !== null) {
              <div class="gantt-pied"><span [style.left.%]="g.auj">Aujourd'hui</span></div>
            }
          </div>
        }
      }
    </section>

    @if (stages.hasValue()) {
      <section class="card apparait">
        <h2><app-icone nom="horloge" />Échéances proches</h2>
        <p class="card-sub">Stages actifs qui se terminent dans les 45 prochains jours, ou en retard.</p>
        <div class="defilement">
          <table class="table">
            <thead><tr><th>Étudiant</th><th>Sujet</th><th>Encadrant</th><th>Fin</th><th>Avancement</th><th>Statut</th></tr></thead>
            <tbody>
              @for (s of echeances(); track s.id) {
                <tr>
                  <td>{{ s.etudiant.prenom }} {{ s.etudiant.nom }}</td>
                  <td><a [routerLink]="['/admin/stages', s.id]">{{ s.sujet }}</a></td>
                  <td>@if (s.encadrant; as e) { {{ e.prenom }} {{ e.nom }} } @else { <span class="badge badge-rejetee">À affecter</span> }</td>
                  <td class="nowrap">{{ s.dateFin | date: 'dd/MM/yyyy' }}<br />
                    @let j = jours(s.dateFin);
                    <span class="small" [class.field-error]="j < 0" [class.muted]="j >= 0">{{ j < 0 ? 'En retard de ' + -j + ' j' : 'J-' + j }}</span>
                  </td>
                  <td style="min-width: 140px">
                    <div class="progress" [class.progress-complet]="s.avancementGlobal === 100"><div class="progress-bar" [style.width.%]="s.avancementGlobal"></div></div>
                    <span class="small muted">{{ s.avancementGlobal }} %</span>
                  </td>
                  <td><app-statut [code]="s.statut" /></td>
                </tr>
              } @empty { <tr><td colspan="6" class="empty">Aucune échéance proche.</td></tr> }
            </tbody>
          </table>
        </div>
      </section>
    }
  `,
})
export class AdminDashboard {
  private readonly api = inject(AdminApi);
  private readonly auth = inject(AuthService);

  protected readonly stats = rxResource({ stream: () => this.api.statistiques() });
  protected readonly stages = rxResource({ stream: () => this.api.stages() });
  protected readonly bonjour = salutation();
  protected readonly prenom = computed(() => this.auth.utilisateur()?.prenom ?? '');
  protected readonly jours = joursRestants;

  protected readonly filtre = signal<Filtre>('tous');
  protected readonly onglets: { code: Filtre; libelle: string }[] = [
    { code: 'tous', libelle: 'Tous' },
    { code: 'actifs', libelle: 'En cours' },
    { code: 'avenir', libelle: 'Affectés' },
    { code: 'termines', libelle: 'Terminés' },
  ];

  protected readonly segments = computed<Segment[]>(() => {
    if (!this.stats.hasValue()) return [];
    const p = this.stats.value().stagesParStatut;
    return (Object.keys(COULEURS) as StatutStage[]).map((st) => ({ libelle: libelle(st), valeur: p[st] ?? 0, couleur: COULEURS[st] }));
  });

  protected readonly tauxValidation = computed(() => {
    if (!this.stats.hasValue()) return 0;
    const s = this.stats.value();
    return s.totalStages ? Math.round((s.stagesParStatut.VALIDE / s.totalStages) * 100) : 0;
  });

  protected readonly moyenneParEncadrant = computed(() => {
    if (!this.stats.hasValue()) return '0';
    const s = this.stats.value();
    const encadres = s.totalStages - s.stagesSansEncadrant;
    return (s.totalEnseignants ? encadres / s.totalEnseignants : 0).toLocaleString('fr-FR', { maximumFractionDigits: 1 });
  });

  protected readonly entreprisesActives = computed(() =>
    this.stats.hasValue() ? this.stats.value().stagesParEntreprise.filter((l) => l.total > 0).length : 0,
  );

  protected readonly echeances = computed<Stage[]>(() => {
    if (!this.stages.hasValue()) return [];
    return this.stages
      .value()
      .filter((s) => (s.statut === 'EN_COURS' || s.statut === 'AFFECTE') && joursRestants(s.dateFin) <= 45)
      .sort((a, b) => a.dateFin.localeCompare(b.dateFin))
      .slice(0, 8);
  });

  /** Positions (en %) des barres du calendrier et des repères de mois. */
  protected readonly gantt = computed(() => {
    const vide = { lignes: [] as { stage: Stage; debut: number; largeur: number }[], mois: [] as { pos: number; libelle: string }[], auj: null as number | null };
    if (!this.stages.hasValue()) return vide;
    const f = this.filtre();
    const liste = this.stages
      .value()
      .filter((s) => f === 'tous' || (f === 'actifs' && s.statut === 'EN_COURS') || (f === 'avenir' && s.statut === 'AFFECTE') || (f === 'termines' && (s.statut === 'TERMINE' || s.statut === 'VALIDE')))
      .sort((a, b) => a.dateDebut.localeCompare(b.dateDebut))
      .slice(0, 12);
    if (liste.length === 0) return vide;

    const jour = (d: string) => new Date(d + 'T00:00:00').getTime();
    const min = new Date(Math.min(...liste.map((s) => jour(s.dateDebut))));
    const max = new Date(Math.max(...liste.map((s) => jour(s.dateFin))));
    const debut = new Date(min.getFullYear(), min.getMonth(), 1).getTime();
    const fin = new Date(max.getFullYear(), max.getMonth() + 1, 1).getTime();
    const pos = (t: number) => ((t - debut) / (fin - debut)) * 100;

    const mois: { pos: number; libelle: string }[] = [];
    const nbMois = (max.getFullYear() - min.getFullYear()) * 12 + max.getMonth() - min.getMonth() + 1;
    const pas = Math.ceil(nbMois / 10);
    for (let i = 0; i < nbMois; i += pas) {
      const d = new Date(min.getFullYear(), min.getMonth() + i, 1);
      const milieu = new Date(d.getFullYear(), d.getMonth(), 15).getTime();
      mois.push({ pos: pos(milieu), libelle: d.toLocaleDateString('fr-FR', { month: 'short', year: '2-digit' }) });
    }
    const maintenant = Date.now();
    return {
      lignes: liste.map((s) => ({ stage: s, debut: pos(jour(s.dateDebut)), largeur: Math.max(pos(jour(s.dateFin)) - pos(jour(s.dateDebut)), 1.5) })),
      mois,
      auj: maintenant >= debut && maintenant <= fin ? pos(maintenant) : null,
    };
  });
}
