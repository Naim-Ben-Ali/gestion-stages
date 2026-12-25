import { NgTemplateOutlet } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  afterNextRender,
  computed,
  effect,
  inject,
  input,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icone, NomIcone } from './icone';

export type Ton = 'blue' | 'gold' | 'green' | 'red';

const reduit = () => typeof matchMedia !== 'undefined' && matchMedia('(prefers-reduced-motion: reduce)').matches;

/** Valeur qui monte de 0 à la cible (effet « compteur »). */
function compteur(cible: () => number, duree = 900) {
  const valeur = signal(0);
  let image = 0;
  effect((onCleanup) => {
    const fin = cible();
    cancelAnimationFrame(image);
    if (reduit()) {
      valeur.set(fin);
      return;
    }
    const debut = performance.now();
    const pas = (t: number) => {
      const p = Math.min((t - debut) / duree, 1);
      valeur.set(fin * (1 - Math.pow(1 - p, 3)));
      if (p < 1) image = requestAnimationFrame(pas);
    };
    image = requestAnimationFrame(pas);
    onCleanup(() => cancelAnimationFrame(image));
  });
  return valeur.asReadonly();
}

/* ------------------------------------------------------------------------ */
/** Carte indicateur : icône, valeur animée, libellé et détail. */
@Component({
  selector: 'app-kpi',
  imports: [Icone, NgTemplateOutlet, RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <ng-template #contenu>
      <div class="haut">
        <span class="ic"><app-icone [nom]="icone()" [taille]="20" /></span>
        <span class="lib">{{ libelle() }}</span>
      </div>
      <div class="val">{{ affiche() }}<small>{{ suffixe() }}</small></div>
      @if (detail()) { <div class="detail">{{ detail() }}</div> }
      <svg class="deco" viewBox="0 0 120 40" preserveAspectRatio="none" aria-hidden="true">
        <path d="M0 32 C 20 30, 30 12, 50 18 S 80 34, 95 14 S 115 8, 120 6" fill="none" stroke="currentColor" stroke-width="2" />
      </svg>
    </ng-template>
    @if (lien(); as l) {
      <a class="kpi" [class]="'kpi ton-' + ton()" [routerLink]="l" [queryParams]="parametres()"><ng-container [ngTemplateOutlet]="contenu" /></a>
    } @else {
      <div class="kpi" [class]="'kpi ton-' + ton()"><ng-container [ngTemplateOutlet]="contenu" /></div>
    }
  `,
  styles: `
    :host { display: block; }
    .kpi {
      position: relative; overflow: hidden; display: block; height: 100%;
      padding: 1.1rem 1.2rem 1rem; border-radius: 16px; color: inherit;
      background: var(--surface); border: 1px solid var(--border); box-shadow: var(--shadow);
      transition: transform .18s, box-shadow .18s, border-color .18s;
    }
    a.kpi:hover { text-decoration: none; transform: translateY(-3px); box-shadow: var(--shadow-lg); border-color: var(--iit-sky); }
    .kpi::before { content: ""; position: absolute; left: 0; top: 0; bottom: 0; width: 4px; background: var(--accent); }
    .haut { display: flex; align-items: center; gap: .65rem; }
    .ic { width: 38px; height: 38px; border-radius: 11px; display: grid; place-items: center; background: var(--accent-soft); color: var(--accent); }
    .lib { font-size: .8rem; font-weight: 600; color: var(--muted); text-transform: uppercase; letter-spacing: .06em; }
    .val { font-family: var(--font-title); font-size: 2.4rem; font-weight: 700; line-height: 1; margin-top: .8rem; color: var(--iit-ink); font-variant-numeric: tabular-nums; }
    .val small { font-size: 1.1rem; margin-left: .15rem; color: var(--muted); }
    .detail { font-size: .82rem; color: var(--muted); margin-top: .35rem; }
    .deco { position: absolute; right: -4px; bottom: 8px; width: 46%; height: 36px; color: var(--accent); opacity: .22; }
    .ton-blue { --accent: var(--iit-blue); --accent-soft: var(--primary-soft); }
    .ton-gold { --accent: var(--iit-gold-strong); --accent-soft: var(--gold-soft); }
    .ton-green { --accent: var(--success); --accent-soft: var(--success-soft); }
    .ton-red { --accent: var(--danger); --accent-soft: var(--danger-soft); }
  `,
})
export class Kpi {
  readonly icone = input.required<NomIcone>();
  readonly libelle = input.required<string>();
  readonly valeur = input.required<number>();
  readonly decimales = input(0);
  readonly suffixe = input('');
  readonly detail = input('');
  readonly ton = input<Ton>('blue');
  readonly lien = input<string | null>(null);
  readonly parametres = input<Record<string, string> | null>(null);

  private readonly anime = compteur(() => this.valeur());
  protected readonly affiche = computed(() =>
    this.anime().toLocaleString('fr-FR', { minimumFractionDigits: this.decimales(), maximumFractionDigits: this.decimales() }),
  );
}

/* ------------------------------------------------------------------------ */
let idUnique = 0;

/** Anneau de progression (0 à 100) avec un dégradé bleu IIT vers or. */
@Component({
  selector: 'app-anneau',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <svg [attr.width]="taille()" [attr.height]="taille()" viewBox="0 0 120 120" role="img" [attr.aria-label]="'Avancement ' + valeur() + ' %'">
      <defs>
        <linearGradient [attr.id]="id" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#1e4b9a" /><stop offset="100%" stop-color="#c8a84b" />
        </linearGradient>
      </defs>
      <circle cx="60" cy="60" r="50" fill="none" [attr.stroke]="clair() ? 'rgba(255,255,255,.18)' : '#e6ebf5'" [attr.stroke-width]="epaisseur()" />
      <circle cx="60" cy="60" r="50" fill="none" [attr.stroke]="'url(#' + id + ')'" [attr.stroke-width]="epaisseur()"
              stroke-linecap="round" [attr.stroke-dasharray]="circonference" [attr.stroke-dashoffset]="decalage()"
              transform="rotate(-90 60 60)" style="transition: stroke-dashoffset 1.1s cubic-bezier(.2,.8,.2,1)" />
      <text x="60" y="60" text-anchor="middle" dominant-baseline="central" class="pct" [attr.fill]="clair() ? '#fff' : '#0d1b3e'">{{ arrondi() }}%</text>
      @if (libelle()) { <text x="60" y="84" text-anchor="middle" class="lib" [attr.fill]="clair() ? '#d3dcf2' : '#64708a'">{{ libelle() }}</text> }
    </svg>
  `,
  styles: `
    :host { display: inline-flex; flex: none; }
    .pct { font-family: var(--font-title); font-weight: 700; font-size: 26px; }
    .lib { font-size: 10px; letter-spacing: .08em; text-transform: uppercase; }
  `,
})
export class Anneau {
  readonly valeur = input.required<number>();
  readonly taille = input(120);
  readonly epaisseur = input(10);
  readonly libelle = input('');
  /** Version pour fond sombre. */
  readonly clair = input(false);

  protected readonly id = 'anneau-' + ++idUnique;
  protected readonly circonference = 2 * Math.PI * 50;
  private readonly pret = signal(false);
  protected readonly arrondi = computed(() => Math.round(this.valeur()));
  protected readonly decalage = computed(() => {
    const v = this.pret() ? Math.max(0, Math.min(100, this.valeur())) : 0;
    return this.circonference * (1 - v / 100);
  });

  constructor() {
    afterNextRender(() => requestAnimationFrame(() => this.pret.set(true)));
  }
}

/* ------------------------------------------------------------------------ */
export interface Segment {
  libelle: string;
  valeur: number;
  couleur: string;
}

/** Diagramme en anneau avec légende ; le survol d'une part la met en avant. */
@Component({
  selector: 'app-donut',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="donut-zone">
      <svg width="190" height="190" viewBox="0 0 200 200" role="img" [attr.aria-label]="titre()">
        <circle cx="100" cy="100" r="74" fill="none" stroke="#eef2f9" stroke-width="26" />
        @for (p of parts(); track p.libelle; let i = $index) {
          <circle cx="100" cy="100" r="74" fill="none" [attr.stroke]="p.couleur"
                  [attr.stroke-width]="survol() === i ? 32 : 26"
                  [attr.stroke-dasharray]="p.longueur + ' ' + circ"
                  [attr.stroke-dashoffset]="-p.debut" transform="rotate(-90 100 100)"
                  [style.opacity]="survol() === null || survol() === i ? 1 : .35"
                  style="transition: stroke-dasharray 1s cubic-bezier(.2,.8,.2,1), stroke-width .2s, opacity .2s; cursor: pointer"
                  (mouseenter)="survol.set(i)" (mouseleave)="survol.set(null)" />
        }
        <text x="100" y="94" text-anchor="middle" class="grand">{{ centre().valeur }}</text>
        <text x="100" y="120" text-anchor="middle" class="petit">{{ centre().libelle }}</text>
      </svg>
      <ul class="legende">
        @for (p of parts(); track p.libelle; let i = $index) {
          <li (mouseenter)="survol.set(i)" (mouseleave)="survol.set(null)" [style.opacity]="survol() === null || survol() === i ? 1 : .5">
            <span class="pastille" [style.background]="p.couleur"></span>{{ p.libelle }}
            <span class="val">{{ p.valeur }}</span><span class="pct">{{ p.pct }} %</span>
          </li>
        }
      </ul>
    </div>
  `,
  styles: `
    .grand { font-family: var(--font-title); font-size: 40px; font-weight: 700; fill: var(--iit-ink); }
    .petit { font-size: 11px; letter-spacing: .1em; text-transform: uppercase; fill: var(--muted); }
    li { cursor: default; transition: opacity .2s; }
  `,
})
export class Donut {
  readonly segments = input.required<Segment[]>();
  readonly titre = input('Répartition');
  readonly unite = input('total');

  protected readonly circ = 2 * Math.PI * 74;
  protected readonly survol = signal<number | null>(null);
  private readonly pret = signal(false);
  private readonly total = computed(() => this.segments().reduce((s, x) => s + x.valeur, 0));

  protected readonly parts = computed(() => {
    const total = this.total() || 1;
    let debut = 0;
    return this.segments().map((s) => {
      const longueur = this.pret() ? (s.valeur / total) * this.circ : 0;
      const part = { ...s, longueur: Math.max(longueur - (s.valeur ? 2 : 0), 0), debut, pct: Math.round((s.valeur / total) * 100) };
      debut += longueur;
      return part;
    });
  });
  protected readonly centre = computed(() => {
    const i = this.survol();
    return i === null ? { valeur: this.total(), libelle: this.unite() } : { valeur: this.segments()[i].valeur, libelle: this.segments()[i].libelle };
  });

  constructor() {
    afterNextRender(() => requestAnimationFrame(() => this.pret.set(true)));
  }
}

/* ------------------------------------------------------------------------ */
export interface Ligne {
  libelle: string;
  total: number;
}

/** Barres horizontales classées, avec rang et valeur. */
@Component({
  selector: 'app-barres',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <ol class="barres">
      @for (l of lignes().slice(0, max()); track l.libelle; let i = $index) {
        <li>
          <span class="rang" [class.podium]="i < 3">{{ i + 1 }}</span>
          <div class="corps">
            <div class="ligne-haut"><span class="lib">{{ l.libelle }}</span><span class="nb">{{ l.total }}</span></div>
            <div class="piste"><div class="rempli" [class]="'rempli ' + couleur()" [style.width.%]="pret() ? (l.total / plafond()) * 100 : 0"></div></div>
          </div>
        </li>
      } @empty { <li class="empty">{{ vide() }}</li> }
    </ol>
  `,
  styles: `
    .barres { list-style: none; margin: 0; padding: 0; display: grid; gap: .8rem; }
    li { display: grid; grid-template-columns: 28px 1fr; gap: .7rem; align-items: center; }
    .rang { width: 26px; height: 26px; border-radius: 8px; display: grid; place-items: center; font-size: .78rem; font-weight: 700; background: var(--surface-2); color: var(--muted); border: 1px solid var(--border); }
    .rang.podium { background: var(--gold-soft); color: #8a6a10; border-color: #ecd9a3; }
    .ligne-haut { display: flex; justify-content: space-between; gap: .5rem; font-size: .88rem; margin-bottom: .3rem; }
    .lib { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
    .nb { font-weight: 700; font-variant-numeric: tabular-nums; }
    .piste { height: 8px; border-radius: 99px; background: #edf1f8; overflow: hidden; }
    .rempli { height: 100%; border-radius: 99px; transition: width 1s cubic-bezier(.2,.8,.2,1); }
    .bleu { background: linear-gradient(90deg, var(--iit-blue), #5b8be0); }
    .or { background: linear-gradient(90deg, #b8891a, var(--iit-gold)); }
    .empty { display: block; }
  `,
})
export class Barres {
  readonly lignes = input.required<Ligne[]>();
  readonly max = input(6);
  readonly couleur = input<'bleu' | 'or'>('bleu');
  readonly vide = input('Aucune donnée.');

  protected readonly pret = signal(false);
  protected readonly plafond = computed(() => Math.max(1, ...this.lignes().map((l) => l.total)));

  constructor() {
    const ref = inject(DestroyRef);
    afterNextRender(() => {
      const id = requestAnimationFrame(() => this.pret.set(true));
      ref.onDestroy(() => cancelAnimationFrame(id));
    });
  }
}
