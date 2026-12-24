import { Routes } from '@angular/router';

import { accueilGuard, authGuard, roleGuard } from './core/guards';

/** Chaque page est chargée à la demande (lazy loading). */
export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login').then((m) => m.Login) },
  { path: '', pathMatch: 'full', canActivate: [accueilGuard], children: [] },
  {
    path: 'mot-de-passe',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/mot-de-passe').then((m) => m.MotDePasse),
  },
  {
    path: 'admin',
    canActivate: [roleGuard('ADMIN')],
    children: [
      { path: '', loadComponent: () => import('./pages/admin/dashboard').then((m) => m.AdminDashboard) },
      { path: 'etudiants', loadComponent: () => import('./pages/admin/etudiants').then((m) => m.Etudiants) },
      { path: 'etudiants/nouveau', loadComponent: () => import('./pages/admin/etudiant-form').then((m) => m.EtudiantForm) },
      { path: 'etudiants/:id', loadComponent: () => import('./pages/admin/etudiant-form').then((m) => m.EtudiantForm) },
      { path: 'enseignants', loadComponent: () => import('./pages/admin/enseignants').then((m) => m.Enseignants) },
      { path: 'enseignants/nouveau', loadComponent: () => import('./pages/admin/enseignant-form').then((m) => m.EnseignantForm) },
      { path: 'enseignants/:id', loadComponent: () => import('./pages/admin/enseignant-form').then((m) => m.EnseignantForm) },
      { path: 'entreprises', loadComponent: () => import('./pages/admin/entreprises').then((m) => m.Entreprises) },
      { path: 'entreprises/nouvelle', loadComponent: () => import('./pages/admin/entreprise-form').then((m) => m.EntrepriseForm) },
      { path: 'entreprises/:id', loadComponent: () => import('./pages/admin/entreprise-form').then((m) => m.EntrepriseForm) },
      { path: 'stages', loadComponent: () => import('./pages/admin/stages').then((m) => m.Stages) },
      { path: 'stages/nouveau', loadComponent: () => import('./pages/admin/stage-form').then((m) => m.StageForm) },
      { path: 'stages/:id', loadComponent: () => import('./pages/admin/stage-detail').then((m) => m.AdminStageDetail) },
      { path: 'stages/:id/modifier', loadComponent: () => import('./pages/admin/stage-form').then((m) => m.StageForm) },
    ],
  },
  {
    path: 'enseignant',
    canActivate: [roleGuard('ENSEIGNANT')],
    children: [
      { path: '', loadComponent: () => import('./pages/enseignant/dashboard').then((m) => m.EnseignantDashboard) },
      { path: 'stages/:id', loadComponent: () => import('./pages/enseignant/stage-suivi').then((m) => m.StageSuivi) },
    ],
  },
  {
    path: 'etudiant',
    canActivate: [roleGuard('ETUDIANT')],
    children: [
      { path: '', loadComponent: () => import('./pages/etudiant/mon-stage').then((m) => m.MonStage) },
    ],
  },
  { path: '**', loadComponent: () => import('./pages/introuvable').then((m) => m.Introuvable) },
];
