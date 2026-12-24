import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';

import { AuthService } from './auth.service';
import { Role } from './models';

/*
 * Les guards servent au confort de navigation. La vraie sécurité est côté serveur :
 * l'API revérifie le token et le rôle à chaque requête.
 */

function versLogin(auth: AuthService, router: Router): UrlTree {
  const expiree = auth.utilisateur() !== null;
  auth.oublier();
  return router.createUrlTree(['/login'], { queryParams: expiree ? { expiree: 1 } : {} });
}

/** Réservé aux utilisateurs connectés. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.token ? true : versLogin(auth, inject(Router));
};

/** Réservé à un rôle : les autres sont renvoyés vers leur propre tableau de bord. */
export function roleGuard(role: Role): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const moi = auth.utilisateur();
    if (!auth.token || !moi) {
      return versLogin(auth, router);
    }
    return moi.role === role ? true : router.parseUrl(AuthService.accueil(moi.role));
  };
}

/** "/" redirige vers le tableau de bord du rôle connecté. */
export const accueilGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const moi = auth.utilisateur();
  return auth.token && moi ? router.parseUrl(AuthService.accueil(moi.role)) : versLogin(auth, router);
};
