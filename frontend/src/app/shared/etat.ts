import { Component, Resource, computed, input } from '@angular/core';

import { messageErreur } from '../core/erreurs';

/** Affiche "Chargement…" ou l'erreur d'une ressource HTTP. N'affiche rien quand les données sont là. */
@Component({
  selector: 'app-etat',
  template: `
    @if (message(); as m) {
      <div class="alert alert-error" role="alert">{{ m }}</div>
    } @else if (ressource().isLoading() && !ressource().hasValue()) {
      <p class="muted">Chargement…</p>
    }
  `,
})
export class Etat {
  readonly ressource = input.required<Resource<unknown>>();
  protected readonly message = computed(() => {
    const erreur = this.ressource().error();
    // rxResource enveloppe parfois l'erreur d'origine dans "cause"
    return erreur ? messageErreur(erreur.cause ?? erreur) : null;
  });
}
