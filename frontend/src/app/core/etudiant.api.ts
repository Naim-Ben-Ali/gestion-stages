import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Etape, Livrable, LivrableRequete, Reunion, Stage, StageDetail } from './models';

const BASE = '/api/etudiant';

/** Appels HTTP de l'étudiant stagiaire (/api/etudiant/**). */
@Injectable({ providedIn: 'root' })
export class EtudiantApi {
  private readonly http = inject(HttpClient);

  stages() {
    return this.http.get<Stage[]>(`${BASE}/stages`);
  }
  stage(id: number) {
    return this.http.get<StageDetail>(`${BASE}/stages/${id}`);
  }
  prochainesReunions() {
    return this.http.get<Reunion[]>(`${BASE}/reunions/prochaines`);
  }
  declarerAvancement(etapeId: number, avancement: number, commentaire: string) {
    return this.http.put<Etape>(`${BASE}/etapes/${etapeId}/avancement`, { avancement, commentaire });
  }
  enregistrerLivrable(stageId: number, id: number | null, requete: LivrableRequete) {
    return id === null
      ? this.http.post<Livrable>(`${BASE}/stages/${stageId}/livrables`, requete)
      : this.http.put<Livrable>(`${BASE}/livrables/${id}`, requete);
  }
  supprimerLivrable(id: number) {
    return this.http.delete<void>(`${BASE}/livrables/${id}`);
  }
}
