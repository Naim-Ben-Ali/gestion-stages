import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AdminApi } from '../../core/admin.api';
import { messageErreur } from '../../core/erreurs';
import { Etudiant } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';

@Component({
  selector: 'app-etudiants',
  imports: [Etat, RouterLink],
  template: `
    <div class="page-head page-head-actions">
      <h1>Étudiants</h1>
      <a class="btn btn-primary" routerLink="/admin/etudiants/nouveau">Nouvel étudiant</a>
    </div>
    <form class="search-form" (submit)="$event.preventDefault(); q.set(champ.value)">
      <input #champ type="search" placeholder="Nom, email ou matricule" aria-label="Rechercher" (search)="q.set(champ.value)" />
      <button class="btn btn-ghost">Rechercher</button>
    </form>
    <app-etat [ressource]="liste" />
    @if (liste.hasValue()) {
      <div class="card defilement">
        <table class="table">
          <thead><tr><th>Matricule</th><th>Nom</th><th>Email</th><th>Filière</th><th>Niveau</th><th>Compte</th><th>Actions</th></tr></thead>
          <tbody>
            @for (x of liste.value(); track x.id) {
              <tr>
                <td class="nowrap">{{ x.matricule }}</td><td>{{ x.prenom }} {{ x.nom }}</td><td>{{ x.email }}</td><td>{{ x.filiere }}</td><td>{{ x.niveau }}</td>
                <td><span class="badge" [class.badge-valide]="x.actif">{{ x.actif ? 'Actif' : 'Désactivé' }}</span></td>
                <td class="actions">
                  <a [routerLink]="['/admin/etudiants', x.id]">Modifier</a>
                  <button type="button" class="link-button" (click)="basculer(x)">{{ x.actif ? 'Désactiver' : 'Activer' }}</button>
                  <button type="button" class="link-button link-danger" (click)="supprimer(x)">Supprimer</button>
                </td>
              </tr>
            } @empty { <tr><td colspan="7" class="empty">Aucun résultat.</td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Etudiants {
  private readonly api = inject(AdminApi);
  private readonly notifications = inject(NotificationService);

  protected readonly q = signal('');
  protected readonly liste = rxResource({ params: () => this.q(), stream: ({ params }) => this.api.etudiants(params) });

  protected basculer(x: Etudiant): void {
    this.executer(this.api.changerStatutCompte('etudiants', x.id, !x.actif), x.actif ? 'Compte désactivé.' : 'Compte activé.');
  }

  protected supprimer(x: Etudiant): void {
    if (confirm(`Supprimer l'étudiant « ${x.prenom} ${x.nom} » ?`)) {
      this.executer(this.api.supprimer('etudiants', x.id), 'Suppression effectuée.');
    }
  }

  private executer(action: Observable<unknown>, succes: string): void {
    action.subscribe({
      next: () => {
        this.notifications.succes(succes);
        this.liste.reload();
      },
      error: (e) => this.notifications.erreur(messageErreur(e)),
    });
  }
}
