import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-introuvable',
  imports: [RouterLink],
  template: `
    <div class="card error-card center">
      <div class="error-code">404</div>
      <h1>Page introuvable</h1>
      <p class="muted">Cette adresse ne correspond à aucune page.</p>
      <a class="btn btn-primary" routerLink="/">Retour à l'accueil</a>
    </div>
  `,
})
export class Introuvable {}
