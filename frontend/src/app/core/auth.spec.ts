import { HttpClient, HttpErrorResponse, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { FormControl, FormGroup } from '@angular/forms';
import { Router, provideRouter } from '@angular/router';
import { beforeEach, describe, expect, it } from 'vitest';

import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';
import { erreurChamp, reporterErreurs } from './erreurs';
import { roleGuard } from './guards';
import { LoginResponse } from './models';

const REPONSE: LoginResponse = {
  accessToken: 'jeton',
  tokenType: 'Bearer',
  expiresIn: 3600,
  utilisateur: { id: 1, email: 'a@iit.tn', nom: 'A', prenom: 'B', role: 'ETUDIANT' },
};

describe('Authentification', () => {
  let http: HttpClient;
  let serveur: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'login', children: [] }]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    serveur = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  function connecter(): void {
    auth.connecter('a@iit.tn', 'x').subscribe();
    const requete = serveur.expectOne('/api/auth/login');
    expect(requete.request.headers.has('Authorization')).toBe(false);
    requete.flush(REPONSE);
  }

  it('ajoute le token aux appels de l’API après connexion', () => {
    connecter();
    http.get('/api/etudiant/stages').subscribe();
    const requete = serveur.expectOne('/api/etudiant/stages');
    expect(requete.request.headers.get('Authorization')).toBe('Bearer jeton');
  });

  it('oublie la session quand le serveur répond 401', () => {
    connecter();
    http.get('/api/etudiant/stages').subscribe({ error: () => undefined });
    serveur.expectOne('/api/etudiant/stages').flush(null, { status: 401, statusText: 'Unauthorized' });
    expect(auth.utilisateur()).toBeNull();
    expect(auth.token).toBeNull();
  });

  it('roleGuard renvoie un étudiant vers son espace s’il ouvre une page admin', () => {
    connecter();
    const executer = (role: 'ADMIN' | 'ETUDIANT') =>
      TestBed.runInInjectionContext(() => roleGuard(role)(null as never, null as never));
    expect(executer('ETUDIANT')).toBe(true);
    expect(TestBed.inject(Router).serializeUrl(executer('ADMIN') as never)).toBe('/etudiant');
  });

  it('reporte les erreurs de validation du serveur sous le bon champ', () => {
    const form = new FormGroup({ email: new FormControl('x') });
    const message = reporterErreurs(
      form,
      new HttpErrorResponse({ status: 400, error: { detail: 'Certains champs sont invalides', erreurs: { email: 'Email déjà pris' } } }),
    );
    expect(message).toBe('Certains champs sont invalides');
    expect(erreurChamp(form.controls.email)).toBe('Email déjà pris');
  });
});
