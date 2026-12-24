import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import {
  Enseignant,
  EnseignantRequete,
  Entreprise,
  EntrepriseRequete,
  Etudiant,
  EtudiantRequete,
  Stage,
  StageDetail,
  StageRequete,
  Statistiques,
  StatutStage,
} from './models';

const BASE = '/api/admin';

/** Appels HTTP de l'administrateur (/api/admin/**). */
@Injectable({ providedIn: 'root' })
export class AdminApi {
  private readonly http = inject(HttpClient);

  statistiques() {
    return this.http.get<Statistiques>(`${BASE}/statistiques`);
  }

  // ---------- Étudiants ----------
  etudiants(q = '') {
    return this.http.get<Etudiant[]>(`${BASE}/etudiants`, { params: this.recherche(q) });
  }
  etudiantsSansStage() {
    return this.http.get<Etudiant[]>(`${BASE}/etudiants/sans-stage`);
  }
  etudiant(id: number) {
    return this.http.get<Etudiant>(`${BASE}/etudiants/${id}`);
  }
  enregistrerEtudiant(id: number | null, requete: EtudiantRequete) {
    return id === null
      ? this.http.post<Etudiant>(`${BASE}/etudiants`, requete)
      : this.http.put<Etudiant>(`${BASE}/etudiants/${id}`, requete);
  }

  // ---------- Enseignants ----------
  enseignants(q = '') {
    return this.http.get<Enseignant[]>(`${BASE}/enseignants`, { params: this.recherche(q) });
  }
  enseignantsActifs() {
    return this.http.get<Enseignant[]>(`${BASE}/enseignants/actifs`);
  }
  enseignant(id: number) {
    return this.http.get<Enseignant>(`${BASE}/enseignants/${id}`);
  }
  enregistrerEnseignant(id: number | null, requete: EnseignantRequete) {
    return id === null
      ? this.http.post<Enseignant>(`${BASE}/enseignants`, requete)
      : this.http.put<Enseignant>(`${BASE}/enseignants/${id}`, requete);
  }

  // ---------- Comptes et suppressions ----------
  changerStatutCompte(type: 'etudiants' | 'enseignants', id: number, actif: boolean) {
    return this.http.patch<void>(`${BASE}/${type}/${id}/statut`, { actif });
  }
  supprimer(type: 'etudiants' | 'enseignants' | 'entreprises' | 'stages', id: number) {
    return this.http.delete<void>(`${BASE}/${type}/${id}`);
  }

  // ---------- Entreprises ----------
  entreprises(q = '') {
    return this.http.get<Entreprise[]>(`${BASE}/entreprises`, { params: this.recherche(q) });
  }
  entreprise(id: number) {
    return this.http.get<Entreprise>(`${BASE}/entreprises/${id}`);
  }
  enregistrerEntreprise(id: number | null, requete: EntrepriseRequete) {
    return id === null
      ? this.http.post<Entreprise>(`${BASE}/entreprises`, requete)
      : this.http.put<Entreprise>(`${BASE}/entreprises/${id}`, requete);
  }

  // ---------- Stages ----------
  stages(filtre: StatutStage | 'SANS_ENCADRANT' | '' = '') {
    let params = new HttpParams();
    if (filtre === 'SANS_ENCADRANT') {
      params = params.set('sansEncadrant', true);
    } else if (filtre) {
      params = params.set('statut', filtre);
    }
    return this.http.get<Stage[]>(`${BASE}/stages`, { params });
  }
  stage(id: number) {
    return this.http.get<StageDetail>(`${BASE}/stages/${id}`);
  }
  enregistrerStage(id: number | null, requete: StageRequete) {
    return id === null
      ? this.http.post<Stage>(`${BASE}/stages`, requete)
      : this.http.put<Stage>(`${BASE}/stages/${id}`, requete);
  }
  affecterEncadrant(stageId: number, enseignantId: number) {
    return this.http.put<Stage>(`${BASE}/stages/${stageId}/encadrant`, { enseignantId });
  }
  changerStatutStage(stageId: number, statut: StatutStage) {
    return this.http.patch<Stage>(`${BASE}/stages/${stageId}/statut`, { statut });
  }

  private recherche(q: string): HttpParams {
    return q.trim() ? new HttpParams().set('q', q.trim()) : new HttpParams();
  }
}
