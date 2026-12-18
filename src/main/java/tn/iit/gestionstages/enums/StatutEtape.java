package tn.iit.gestionstages.enums;

/**
 * A_FAIRE → EN_COURS (avancement 1–99 %) → DECLAREE (100 %, à valider) → VALIDEE ou REJETEE.
 * Après un rejet, l'étudiant déclare à nouveau son avancement.
 */
public enum StatutEtape {
    A_FAIRE,
    EN_COURS,  // l'étudiant a déclaré un avancement partiel
    DECLAREE,  // l'étudiant déclare l'étape terminée : en attente de validation
    VALIDEE,   // l'encadrant a validé
    REJETEE    // l'encadrant a demandé des corrections
}
