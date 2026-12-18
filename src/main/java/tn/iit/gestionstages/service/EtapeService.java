package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.EtapeStage;

import java.util.List;

/**
 * Étapes de progression.
 * Cycle : A_FAIRE → (étudiant déclare) DECLAREE → (encadrant) VALIDEE ou REJETEE → (re-déclaration) DECLAREE…
 */
public interface EtapeService {

    List<EtapeStage> findByStage(Long stageId);

    EtapeStage findById(Long id);

    /** Étapes déclarées par les étudiants de cet encadrant, en attente de sa validation. */
    List<EtapeStage> findAValider(Long enseignantId);

    // ------------------------- Encadrant -------------------------

    /** L'encadrant définit une étape. L'ordre doit être unique dans le stage. */
    EtapeStage ajouter(Long stageId, EtapeStage etape, Long enseignantId);

    /** Modification interdite pour une étape déjà validée. */
    EtapeStage modifier(Long etapeId, EtapeStage donnees, Long enseignantId);

    /** Suppression possible seulement si l'étape est encore A_FAIRE. */
    void supprimer(Long etapeId, Long enseignantId);

    /** Étape DECLAREE → VALIDEE (avancement 100 %). Les étapes précédentes doivent être validées. */
    EtapeStage valider(Long etapeId, Long enseignantId, String commentaire);

    /** Étape DECLAREE → REJETEE, avec un motif obligatoire. */
    EtapeStage rejeter(Long etapeId, Long enseignantId, String motif);

    // ------------------------- Étudiant -------------------------

    /** "Déclarer l'avancement" : avancement 0–100, l'étape passe DECLAREE. */
    EtapeStage declarerAvancement(Long etapeId, Long etudiantId, int avancement, String commentaire);
}
