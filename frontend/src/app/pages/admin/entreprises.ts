import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AdminApi } from '../../core/admin.api';
import { messageErreur } from '../../core/erreurs';
import { Entreprise } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';

@Component({
  selector: 'app-entreprises',
  imports: [Etat, RouterLink],
  template: `
    <div class="page-head page-head-actions">
      <h1>Entreprises d'accueil</h1>
      <a class="btn btn-primary" routerLink="/admin/entreprises/nouvelle">Nouvelle entreprise</a>
    </div>
    <form class="search-form" (submit)="$event.preventDefault(); q.set(champ.value)">
      <input #champ type="search" placeholder="Nom, secteur ou adresse" aria-label="Rechercher" (search)="q.set(champ.value)" />
      <button class="btn btn-ghost">Rechercher</button>
    </form>
    <app-etat [ressource]="liste" />
    @if (liste.hasValue()) {
      <div class="card defilement">
        <table class="table">
          <thead><tr><th>Nom</th><th>Secteur</th><th>Adresse</th><th>Contact</th><th>Tuteur</th><th>Actions</th></tr></thead>
          <tbody>
            @for (x of liste.value(); track x.id) {
              <tr>
                <td>{{ x.nom }}</td><td>{{ x.secteur }}</td><td>{{ x.adresse }}</td><td>{{ x.emailContact }}<br />{{ x.telephone }}</td><td>{{ x.tuteurEntreprise }}</td>
                <td class="actions">
                  <a [routerLink]="['/admin/entreprises', x.id]">Modifier</a>
                  <button type="button" class="link-button link-danger" (click)="supprimer(x)">Supprimer</button>
                </td>
              </tr>
            } @empty { <tr><td colspan="6" class="empty">Aucun résultat.</td></tr> }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class Entreprises {
  private readonly api = inject(AdminApi);
  private readonly notifications = inject(NotificationService);

  protected readonly q = signal('');
  protected readonly liste = rxResource({ params: () => this.q(), stream: ({ params }) => this.api.entreprises(params) });

  protected supprimer(x: Entreprise): void {
    if (confirm(`Supprimer l'entreprise « ${x.nom} » ?`)) {
      this.executer(this.api.supprimer('entreprises', x.id), 'Suppression effectuée.');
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
