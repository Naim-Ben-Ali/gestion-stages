# Front CSR (Angular)

Interface Angular de l'application « Gestion des stages ». Elle consomme l'API REST Spring Boot (`/api/**`) avec un token JWT.

## Lancer en développement

1. Démarrer MySQL et créer la base une seule fois : `CREATE DATABASE gestionstages;`
2. À la racine du projet : `./mvnw spring-boot:run` (port 8080)
3. Dans `frontend/` : `npm install`, puis `npm start`
4. Ouvrir http://localhost:4200

`proxy.conf.json` redirige `/api` vers `http://localhost:8080`.

Comptes de démonstration : `admin@iit.tn` / `Admin@2026`, `sami.trabelsi@iit.tn` / `Enseignant@2026`, `amine.jlassi@iit.tn` / `Etudiant@2026`.

Tests : `npm test` (front), `./mvnw test -Dtest=ApiRestIntegrationTest` (API, sur base H2).

## Organisation

- `core/` : modèles, services HTTP, session JWT, intercepteur, guards, erreurs
- `shared/` : composants réutilisés par plusieurs pages
- `pages/` : une page par route, rangée par rôle

## Endpoints REST

| Méthode | URL | Rôle |
|---|---|---|
| POST | `/api/auth/login` | public |
| GET | `/api/auth/me` | connecté |
| PUT | `/api/auth/mot-de-passe` | connecté |
| GET | `/api/admin/statistiques` | ADMIN |
| GET, POST | `/api/admin/etudiants`, `/enseignants`, `/entreprises` (`?q=` pour chercher) | ADMIN |
| GET, PUT, DELETE | `/api/admin/{etudiants,enseignants,entreprises}/{id}` | ADMIN |
| PATCH | `/api/admin/{etudiants,enseignants}/{id}/statut` | ADMIN |
| GET | `/api/admin/etudiants/sans-stage`, `/api/admin/enseignants/actifs` | ADMIN |
| GET, POST | `/api/admin/stages` (`?statut=`, `?sansEncadrant=true`) | ADMIN |
| GET, PUT, DELETE | `/api/admin/stages/{id}` | ADMIN |
| PUT | `/api/admin/stages/{id}/encadrant` | ADMIN |
| PATCH | `/api/admin/stages/{id}/statut` | ADMIN |
| GET | `/api/enseignant/etudiants`, `/stages`, `/stages/{id}`, `/etapes/a-valider`, `/reunions/prochaines` | ENSEIGNANT |
| POST | `/api/enseignant/stages/{id}/{etapes,reunions,observations}` | ENSEIGNANT |
| PUT, DELETE | `/api/enseignant/{etapes,reunions,observations}/{id}` | ENSEIGNANT |
| POST | `/api/enseignant/etapes/{id}/valider`, `/rejeter` | ENSEIGNANT |
| PUT | `/api/enseignant/reunions/{id}/compte-rendu` | ENSEIGNANT |
| GET | `/api/etudiant/stages`, `/stages/{id}`, `/reunions/prochaines` | ETUDIANT |
| PUT | `/api/etudiant/etapes/{id}/avancement` | ETUDIANT |
| POST | `/api/etudiant/stages/{id}/livrables` | ETUDIANT |
| PUT, DELETE | `/api/etudiant/livrables/{id}` | ETUDIANT |

Erreurs au format Problem Details (RFC 9457) : 400 validation ou règle métier, 401 token absent ou expiré, 403 accès refusé, 404 introuvable, 409 doublon.
