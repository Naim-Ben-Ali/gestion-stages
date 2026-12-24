import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { AuthService } from './auth.service';

/** Ajoute le token JWT à chaque appel de l'API, et renvoie au login si le serveur répond 401. */
export const authInterceptor: HttpInterceptorFn = (requete, suivant) => {
  const auth = inject(AuthService);
  if (!requete.url.startsWith('/api/') || requete.url === '/api/auth/login') {
    return suivant(requete);
  }

  const token = auth.token;
  const avecToken = token
    ? requete.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : requete;

  return suivant(avecToken).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401) {
        auth.deconnecter(true);
      }
      return throwError(() => erreur);
    }),
  );
};
