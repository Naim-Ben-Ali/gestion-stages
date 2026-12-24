import { Component, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { AdminApi } from '../../core/admin.api';
import { messageErreur } from '../../core/erreurs';
import { Enseignant } from '../../core/models';
import { NotificationService } from '../../core/notification.service';
import { Etat } from '../../shared/etat';

@Component({
  selector: 'app-enseignants',
  imports: [Etat, RouterLink],
  template: `
    <div class="page-head page-head-actions">
      <h1>Enseignants</h1>
      <a class="btn btn-primary" routerLink="/admin/enseignants/nouveau">Nouvel enseignant</a>
    </div>
    <form class="search-form" (submit)="$event.preventDefault(); q.set(champ.value)">
      <input #champ type="search" placeholder="Nom, email ou département" aria-label="Rechercher" (search)="q.set(champ.value)" />
      <button class="btn btn-ghost">Rechercher</button>
    </form>
    <app-etat [ressource]="liste" />
    @if (liste.hasValue()) {
      <div class="card defilement">
        <table class="table">
          <thead><tr><th>Nom</th><th>Email</th><th>Grade</th><th>Département</th><th>Compte</th><th>Actions</th></tr></thead>
          <tbody>
            @for (x of liste.value(); track x.id) {
              <tr>
                <td>{{ x.prenom }} {{ x.nom }}</td><td>{{ x.email }}</td><td>{{ x.grade }}</td><td>{{ x.departement }}</td>
                <td><span class="badge" [class.badge-valide]="x.actif">{{ x.actif ? 'Actif' : 'Désactivé' }}</span></td>
                <td class="actions">
                  <a [routerLink]="['/admin/enseignants', x.id]">Modifier</a>
                  <button type="button" class="link-button" (click)="basculer(x)">{{ x.actif ? 'Désactiver' : 'Activer' }}</button>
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
export class Enseignants {
  private readonly api = inject(AdminApi);
  private readonly notifications = inject(NotificationService);

  protected readonly q = signal('');
  protected readonly liste = rxResource({ params: () => this.q(), stream: ({ params }) => this.api.enseignants(params) });

  protected basculer(x: Enseignant): void {
    this.executer(this.api.changerStatutCompte('enseignants', x.id, !x.actif), x.actif ? 'Compte désactivé.' : 'Compte activé.');
  }

  protected supprimer(x: Enseignant): void {
    if (confirm(`Supprimer l'enseignant « ${x.prenom} ${x.nom} » ?`)) {
      this.executer(this.api.supprimer('enseignants', x.id), 'Suppression effectuée.');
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
