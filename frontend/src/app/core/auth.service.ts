import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { LoginResponse, Role, UtilisateurInfo } from './models';

interface Session {
  token: string;
  /** Date d'expiration du token (ms). */
  expireA: number;
  utilisateur: UtilisateurInfo;
}

const CLE = 'gestion-stages.session';

/**
 * Session de l'utilisateur. Le token est gardé en sessionStorage :
 * il survit à un rechargement de la page, mais disparaît à la fermeture de l'onglet.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly session = signal<Session | null>(this.lireSession());

  readonly utilisateur = computed(() => this.session()?.utilisateur ?? null);

  /** Token encore valide, sinon null. */
  get token(): string | null {
    const s = this.session();
    return s && s.expireA > Date.now() ? s.token : null;
  }

  connecter(email: string, motDePasse: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/login', { email, motDePasse }).pipe(
      tap((r) => {
        const session: Session = {
          token: r.accessToken,
          expireA: Date.now() + r.expiresIn * 1000,
          utilisateur: r.utilisateur,
        };
        sessionStorage.setItem(CLE, JSON.stringify(session));
        this.session.set(session);
      }),
    );
  }

  changerMotDePasse(ancienMotDePasse: string, nouveauMotDePasse: string): Observable<void> {
    return this.http.put<void>('/api/auth/mot-de-passe', { ancienMotDePasse, nouveauMotDePasse });
  }

  /** Le JWT est sans état côté serveur : se déconnecter, c'est l'oublier côté client. */
  deconnecter(expiree = false): void {
    this.oublier();
    void this.router.navigate(['/login'], { queryParams: expiree ? { expiree: 1 } : {} });
  }

  oublier(): void {
    sessionStorage.removeItem(CLE);
    this.session.set(null);
  }

  static accueil(role: Role): string {
    return { ADMIN: '/admin', ENSEIGNANT: '/enseignant', ETUDIANT: '/etudiant' }[role];
  }

  private lireSession(): Session | null {
    try {
      const session = JSON.parse(sessionStorage.getItem(CLE) ?? 'null') as Session | null;
      return session && session.expireA > Date.now() ? session : null;
    } catch {
      return null;
    }
  }
}
