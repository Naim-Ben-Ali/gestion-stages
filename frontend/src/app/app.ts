import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from './core/auth.service';
import { NotificationService } from './core/notification.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.utilisateur(); as moi) {
      <header class="topbar">
        <div class="topbar-inner">
          <a class="brand" routerLink="/"><span class="brand-mark">IIT</span><span>Gestion des stages</span></a>
          <nav class="menu" aria-label="Menu principal">
            @switch (moi.role) {
              @case ('ADMIN') {
                <a routerLink="/admin" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: true }">Tableau de bord</a>
                <a routerLink="/admin/stages" routerLinkActive="actif">Stages</a>
                <a routerLink="/admin/etudiants" routerLinkActive="actif">Étudiants</a>
                <a routerLink="/admin/enseignants" routerLinkActive="actif">Enseignants</a>
                <a routerLink="/admin/entreprises" routerLinkActive="actif">Entreprises</a>
              }
              @case ('ENSEIGNANT') {
                <a routerLink="/enseignant" routerLinkActive="actif">Tableau de bord</a>
              }
              @case ('ETUDIANT') {
                <a routerLink="/etudiant" routerLinkActive="actif">Mon stage</a>
              }
            }
          </nav>
          <div class="user">
            <a class="user-name" routerLink="/mot-de-passe" title="Changer mon mot de passe">{{ moi.prenom }} {{ moi.nom }}</a>
            <span class="role-tag">{{ moi.role }}</span>
            <button type="button" class="btn btn-ghost btn-sm" (click)="auth.deconnecter()">Déconnexion</button>
          </div>
        </div>
      </header>
    }

    <main class="container"><router-outlet /></main>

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
}
