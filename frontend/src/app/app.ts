import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';

import { AuthService } from './core/auth.service';
import { Role } from './core/models';
import { NotificationService } from './core/notification.service';
import { Icone, NomIcone } from './shared/icone';

interface Lien {
  chemin: string;
  libelle: string;
  icone: NomIcone;
  exact?: boolean;
}

const MENUS: Record<Role, Lien[]> = {
  ADMIN: [
    { chemin: '/admin', libelle: 'Tableau de bord', icone: 'tableau', exact: true },
    { chemin: '/admin/stages', libelle: 'Stages', icone: 'mallette' },
    { chemin: '/admin/etudiants', libelle: 'Étudiants', icone: 'etudiant' },
    { chemin: '/admin/enseignants', libelle: 'Enseignants', icone: 'utilisateurs' },
    { chemin: '/admin/entreprises', libelle: 'Entreprises', icone: 'entreprise' },
  ],
  ENSEIGNANT: [{ chemin: '/enseignant', libelle: 'Tableau de bord', icone: 'tableau', exact: true }],
  ETUDIANT: [{ chemin: '/etudiant', libelle: 'Mon stage', icone: 'mallette', exact: true }],
};

const ESPACES: Record<Role, string> = {
  ADMIN: 'Espace administrateur',
  ENSEIGNANT: 'Espace encadrant',
  ETUDIANT: 'Espace étudiant',
};

const ROLES: Record<Role, string> = { ADMIN: 'Admin', ENSEIGNANT: 'Encadrant', ETUDIANT: 'Étudiant' };

/** Titre de la barre supérieure, déduit de l'adresse. */
function titrePage(url: string): string {
  const regles: [RegExp, string][] = [
    [/^\/admin\/stages\/nouveau/, 'Nouveau stage'],
    [/^\/admin\/stages\/\d+\/modifier/, 'Modifier le stage'],
    [/^\/admin\/stages\/\d+/, 'Fiche du stage'],
    [/^\/admin\/stages/, 'Stages'],
    [/^\/admin\/etudiants/, 'Étudiants'],
    [/^\/admin\/enseignants/, 'Enseignants'],
    [/^\/admin\/entreprises/, 'Entreprises'],
    [/^\/enseignant\/stages\/\d+/, 'Suivi du stage'],
    [/^\/etudiant/, 'Mon stage'],
    [/^\/mot-de-passe/, 'Mot de passe'],
  ];
  return regles.find(([r]) => r.test(url))?.[1] ?? 'Tableau de bord';
}

@Component({
  selector: 'app-root',
  imports: [DatePipe, Icone, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.utilisateur(); as moi) {
      <div class="shell">
        <aside class="sidebar" [class.ouverte]="menuOuvert()" aria-label="Navigation">
          <a class="brand" routerLink="/" (click)="menuOuvert.set(false)">
            <span class="brand-mark">IIT</span>
            <span class="brand-text"><strong>Gestion des stages</strong><small>Institut International de Technologie</small></span>
          </a>
          <nav class="nav" aria-label="Menu principal">
            <div class="nav-title">{{ espace() }}</div>
            @for (l of menu(); track l.chemin) {
              <a [routerLink]="l.chemin" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: !!l.exact }" (click)="menuOuvert.set(false)">
                <app-icone [nom]="l.icone" />{{ l.libelle }}
              </a>
            }
          </nav>
          <div class="side-user">
            <span class="avatar" aria-hidden="true">{{ initiales() }}</span>
            <span class="user-name" [title]="moi.email">{{ moi.prenom }} {{ moi.nom }}</span>
            <span class="role-tag">{{ role() }}</span>
            <div class="side-actions">
              <a routerLink="/mot-de-passe" (click)="menuOuvert.set(false)"><app-icone nom="cadenas" [taille]="15" />Mot de passe</a>
              <button type="button" (click)="auth.deconnecter()"><app-icone nom="sortie" [taille]="15" />Déconnexion</button>
            </div>
          </div>
        </aside>
        <div class="voile" [class.visible]="menuOuvert()" (click)="menuOuvert.set(false)"></div>

        <div class="main-area">
          <header class="topbar">
            <button type="button" class="btn btn-ghost btn-icone burger" (click)="menuOuvert.set(true)" aria-label="Ouvrir le menu">
              <app-icone nom="menu" />
            </button>
            <div class="topbar-title"><small>{{ espace() }}</small><strong>{{ titre() }}</strong></div>
            <div class="topbar-right">
              <span class="chip hide-sm"><app-icone nom="calendrier" [taille]="15" />{{ aujourdhui | date: 'EEEE d MMMM y' }}</span>
              <span class="chip chip-live hide-sm">En ligne</span>
            </div>
          </header>
          <main class="container"><router-outlet /></main>
          <footer class="page-footer"><strong>IIT Sfax</strong> · Institut International de Technologie · « We inspire minds! »</footer>
        </div>
      </div>
    } @else {
      <router-outlet />
    }

    <div class="toast" role="status">
      @if (notifications.message(); as m) {
        <div class="alert" [class.alert-success]="m.type === 'succes'" [class.alert-error]="m.type === 'erreur'">{{ m.texte }}</div>
      }
    </div>
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
  protected readonly notifications = inject(NotificationService);
  private readonly router = inject(Router);

  protected readonly aujourdhui = new Date();
  protected readonly menuOuvert = signal(false);

  private readonly url = toSignal(
    this.router.events.pipe(filter((e) => e instanceof NavigationEnd), map((e) => e.urlAfterRedirects)),
    { initialValue: this.router.url },
  );
  protected readonly titre = computed(() => titrePage(this.url()));
  protected readonly menu = computed(() => MENUS[this.auth.utilisateur()?.role ?? 'ETUDIANT']);
  protected readonly espace = computed(() => ESPACES[this.auth.utilisateur()?.role ?? 'ETUDIANT']);
  protected readonly role = computed(() => ROLES[this.auth.utilisateur()?.role ?? 'ETUDIANT']);
  protected readonly initiales = computed(() => {
    const u = this.auth.utilisateur();
    return u ? (u.prenom[0] ?? '') + (u.nom[0] ?? '') : '';
  });
}
