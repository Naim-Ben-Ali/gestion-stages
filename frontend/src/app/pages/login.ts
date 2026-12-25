import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../core/auth.service';
import { erreurChamp, messageErreur } from '../core/erreurs';
import { Icone } from '../shared/icone';
import { Scene3d } from '../shared/scene3d';

@Component({
  selector: 'app-login',
  imports: [Icone, ReactiveFormsModule, Scene3d],
  template: `
    <div class="login-shell">
      <section class="login-hero" aria-label="Présentation">
        <app-scene3d mode="reseau" />
        <div class="hero-brand">
          <span class="brand-mark brand-mark-lg">IIT</span>
          <span class="brand-text"><strong>Institut International de Technologie</strong><small>Université Nord Américaine Privée · Sfax</small></span>
        </div>

        <div class="hero-copy">
          <div class="hero-kicker">Plateforme des stages</div>
          <h1>Prenez votre <span>envol</span>,<br />nous suivons le parcours.</h1>
          <p>Un seul espace pour l'administration, les encadrants et les étudiants : affectation, étapes, réunions, livrables et validation.</p>
        </div>

        <div class="hero-points">
          <div class="hero-point"><app-icone nom="cible" [taille]="22" /><strong>Étapes suivies</strong>Avancement déclaré puis validé par l'encadrant.</div>
          <div class="hero-point"><app-icone nom="reunion" [taille]="22" /><strong>Réunions</strong>Ordre du jour, comptes rendus et observations.</div>
          <div class="hero-point"><app-icone nom="tendance" [taille]="22" /><strong>Tableaux de bord</strong>Indicateurs et alertes en temps réel.</div>
        </div>
      </section>

      <section class="login-panel">
        <div class="auth-card">
          <div class="auth-brand">
            <div class="hero-kicker" style="color: var(--iit-gold-strong)">Connexion</div>
            <h1>Bienvenue</h1>
            <p>Connectez-vous à votre espace avec votre adresse institutionnelle.</p>
          </div>

          @if (erreur(); as e) { <div class="alert alert-error" role="alert">{{ e }}</div> }
          @else if (expiree()) { <div class="alert alert-warn">Votre session a expiré, reconnectez-vous.</div> }

          <form class="form" [formGroup]="form" (ngSubmit)="valider()">
            <label for="email">Email</label>
            <div class="champ-icone">
              <app-icone nom="mail" />
              <input id="email" type="email" formControlName="email" autocomplete="username" placeholder="prenom.nom@iit.tn" />
            </div>
            @if (champ(form.controls.email); as m) { <span class="field-error">{{ m }}</span> }

            <label for="motDePasse">Mot de passe</label>
            <div class="champ-icone">
              <app-icone nom="cadenas" />
              <input id="motDePasse" [type]="visible() ? 'text' : 'password'" formControlName="motDePasse" autocomplete="current-password" />
              <button type="button" class="oeil" (click)="visible.set(!visible())" [attr.aria-label]="visible() ? 'Masquer le mot de passe' : 'Afficher le mot de passe'">
                <app-icone [nom]="visible() ? 'oeilBarre' : 'oeil'" />
              </button>
            </div>
            @if (champ(form.controls.motDePasse); as m) { <span class="field-error">{{ m }}</span> }

            <button class="btn btn-primary btn-block" [disabled]="envoi()">
              {{ envoi() ? 'Connexion…' : 'Se connecter' }} @if (!envoi()) { <app-icone nom="chevron" /> }
            </button>
          </form>
          <p class="hint">Les comptes sont créés par l'administration de l'IIT.</p>
          <div class="auth-foot">IIT Sfax · Route de Mharza km 1,5 · « We inspire minds! »</div>
        </div>
      </section>
    </div>
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** ?expiree=1 : lu automatiquement dans l'URL. */
  readonly expiree = input<string>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
  });
  protected readonly erreur = signal<string | null>(null);
  protected readonly envoi = signal(false);
  protected readonly visible = signal(false);
  protected readonly champ = erreurChamp;

  protected valider(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;

    const { email, motDePasse } = this.form.getRawValue();
    this.erreur.set(null);
    this.envoi.set(true);
    this.auth.connecter(email, motDePasse).subscribe({
      next: (r) => void this.router.navigateByUrl(AuthService.accueil(r.utilisateur.role)),
      error: (e) => {
        this.erreur.set(messageErreur(e));
        this.envoi.set(false);
      },
    });
  }
}
