/** Miroir TypeScript des DTO Java (packages dto.reponse, dto.requete, dto.auth et dto.statistiques). */

export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';
export type StatutStage = 'AFFECTE' | 'EN_COURS' | 'TERMINE' | 'VALIDE';
export type StatutEtape = 'A_FAIRE' | 'EN_COURS' | 'DECLAREE' | 'VALIDEE' | 'REJETEE';
export type ModeReunion = 'PRESENTIEL' | 'EN_LIGNE';
export type TypeObservation = 'OBSERVATION' | 'RECOMMANDATION';

// ---------- Authentification ----------
export interface UtilisateurInfo {
  id: number;
  email: string;
  nom: string;
  prenom: string;
  role: Role;
}
export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  /** Durée de validité en secondes. */
  expiresIn: number;
  utilisateur: UtilisateurInfo;
}

// ---------- Réponses ----------
export interface Etudiant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  matricule: string;
  filiere: string | null;
  niveau: string | null;
  actif: boolean;
}
export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string | null;
  grade: string | null;
  departement: string | null;
  actif: boolean;
}
export interface Entreprise {
  id: number;
  nom: string;
  secteur: string | null;
  adresse: string | null;
  emailContact: string | null;
  telephone: string | null;
  tuteurEntreprise: string | null;
}
export interface Stage {
  id: number;
  sujet: string;
  description: string | null;
  dateDebut: string;
  dateFin: string;
  statut: StatutStage;
  avancementGlobal: number;
  etudiant: Etudiant;
  entreprise: Entreprise;
  encadrant: Enseignant | null;
}
export interface Etape {
  id: number;
  ordre: number;
  titre: string;
  description: string | null;
  dateEcheance: string | null;
  avancement: number;
  statut: StatutEtape;
  commentaireEtudiant: string | null;
  commentaireEncadrant: string | null;
  dateValidation: string | null;
  stageId: number;
  stageSujet: string;
  etudiant: string;
}
export interface Reunion {
  id: number;
  dateReunion: string;
  mode: ModeReunion;
  lieu: string | null;
  ordreDuJour: string | null;
  compteRendu: string | null;
  stageId: number;
  stageSujet: string;
  etudiant: string;
}
export interface Observation {
  id: number;
  type: TypeObservation;
  contenu: string;
  dateCreation: string;
  auteurId: number;
  auteur: string;
  reunionId: number | null;
}
export interface Livrable {
  id: number;
  titre: string;
  lien: string;
  description: string | null;
  dateDepot: string;
  etapeId: number | null;
  etape: string | null;
}
export interface StageDetail {
  stage: Stage;
  etapes: Etape[];
  reunions: Reunion[];
  observations: Observation[];
  livrables: Livrable[];
}
export interface CompteParLibelle {
  libelle: string;
  total: number;
}
export interface Statistiques {
  totalStages: number;
  stagesParStatut: Record<StatutStage, number>;
  stagesSansEncadrant: number;
  stagesParEntreprise: CompteParLibelle[];
  stagesParEncadrant: CompteParLibelle[];
  totalEtudiants: number;
  etudiantsSansStageActif: number;
  totalEnseignants: number;
  totalEntreprises: number;
  etapesEnAttenteValidation: number;
  avancementMoyen: number;
}

// ---------- Requêtes ----------
export type EtudiantRequete = Omit<Etudiant, 'id' | 'actif'> & { motDePasse: string | null };
export type EnseignantRequete = Omit<Enseignant, 'id' | 'actif'> & { motDePasse: string | null };
export type EntrepriseRequete = Omit<Entreprise, 'id'>;
export interface StageRequete {
  sujet: string;
  description: string | null;
  dateDebut: string;
  dateFin: string;
  entrepriseId: number | null;
  etudiantId: number | null;
}
export type EtapeRequete = Pick<Etape, 'titre' | 'ordre' | 'description' | 'dateEcheance'>;
export type ReunionRequete = Pick<Reunion, 'dateReunion' | 'mode' | 'lieu' | 'ordreDuJour'>;
export type ObservationRequete = Pick<Observation, 'type' | 'contenu' | 'reunionId'>;
export type LivrableRequete = Pick<Livrable, 'titre' | 'lien' | 'description' | 'etapeId'>;

/** Format d'erreur de l'API (ProblemDetail, RFC 9457). */
export interface ProblemeApi {
  title?: string;
  status?: number;
  detail?: string;
  erreurs?: Record<string, string>;
}
