import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import {
  Etape,
  EtapeRequete,
  Observation,
  ObservationRequete,
  Reunion,
  ReunionRequete,
  Stage,
  StageDetail,
} from './models';

const BASE = '/api/enseignant';

/** Appels HTTP de l'enseignant encadrant (/api/enseignant/**). */
@Injectable({ providedIn: 'root' })
export class EnseignantApi {
  private readonly http = inject(HttpClient);

  stages() {
    return this.http.get<Stage[]>(`${BASE}/stages`);
  }
  stage(id: number) {
    return this.http.get<StageDetail>(`${BASE}/stages/${id}`);
  }
  etapesAValider() {
    return this.http.get<Etape[]>(`${BASE}/etapes/a-valider`);
  }
  prochainesReunions() {
    return this.http.get<Reunion[]>(`${BASE}/reunions/prochaines`);
  }

  // ---------- Étapes ----------
  enregistrerEtape(stageId: number, id: number | null, requete: EtapeRequete) {
    return id === null
      ? this.http.post<Etape>(`${BASE}/stages/${stageId}/etapes`, requete)
      : this.http.put<Etape>(`${BASE}/etapes/${id}`, requete);
  }
  supprimerEtape(id: number) {
    return this.http.delete<void>(`${BASE}/etapes/${id}`);
  }
  deciderEtape(id: number, decision: 'valider' | 'rejeter', commentaire: string) {
    return this.http.post<Etape>(`${BASE}/etapes/${id}/${decision}`, { commentaire });
  }

  // ---------- Réunions ----------
  enregistrerReunion(stageId: number, id: number | null, requete: ReunionRequete) {
    return id === null
      ? this.http.post<Reunion>(`${BASE}/stages/${stageId}/reunions`, requete)
      : this.http.put<Reunion>(`${BASE}/reunions/${id}`, requete);
  }
  saisirCompteRendu(id: number, compteRendu: string) {
    return this.http.put<Reunion>(`${BASE}/reunions/${id}/compte-rendu`, { compteRendu });
  }
  supprimerReunion(id: number) {
    return this.http.delete<void>(`${BASE}/reunions/${id}`);
  }

  // ---------- Observations ----------
  enregistrerObservation(stageId: number, id: number | null, requete: ObservationRequete) {
    return id === null
      ? this.http.post<Observation>(`${BASE}/stages/${stageId}/observations`, requete)
      : this.http.put<Observation>(`${BASE}/observations/${id}`, requete);
  }
  supprimerObservation(id: number) {
    return this.http.delete<void>(`${BASE}/observations/${id}`);
  }
}
