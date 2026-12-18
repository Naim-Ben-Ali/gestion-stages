package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;

import java.util.List;
import java.util.Optional;

/**
 * Cycle de vie d'un stage :
 * AFFECTE (créé, sans encadrant) → EN_COURS (encadrant affecté) → TERMINE → VALIDE.
 */
public interface StageService {

    List<Stage> findAll();

    /** Charge le stage avec son étudiant, son entreprise et son encadrant. */
    Stage findById(Long id);

    List<Stage> findByStatut(StatutStage statut);

    List<Stage> findByEtudiant(Long etudiantId);

    List<Stage> findByEncadrant(Long enseignantId);

    List<Stage> findByEntreprise(Long entrepriseId);

    /** Stages qui attendent l'affectation d'un encadrant. */
    List<Stage> findSansEncadrant();

    /** Stage en cours (AFFECTE ou EN_COURS) d'un étudiant, s'il en a un. */
    Optional<Stage> findStageActif(Long etudiantId);

    /** Règles : dateFin > dateDebut, un seul stage actif par étudiant. Statut initial : AFFECTE. */
    Stage creer(Stage stage, Long etudiantId, Long entrepriseId);

    /** Modifie sujet, description, dates et entreprise. Interdit si le stage est TERMINE ou VALIDE. */
    Stage modifier(Long id, Stage donnees, Long entrepriseId);

    /** Affecte (ou change) l'encadrant. Un stage AFFECTE passe automatiquement EN_COURS. */
    Stage affecterEncadrant(Long stageId, Long enseignantId);

    /** Fait avancer le statut en respectant l'ordre AFFECTE → EN_COURS → TERMINE → VALIDE. */
    Stage changerStatut(Long stageId, StatutStage nouveauStatut);

    /** Suppression possible seulement tant que le stage n'a pas démarré (AFFECTE). */
    void supprimer(Long id);

    // ------------- Contrôles d'accès utilisés par les autres services -------------

    /** Retourne le stage si l'enseignant en est l'encadrant, sinon AccessDeniedException. */
    Stage verifierEncadrant(Long stageId, Long enseignantId);

    /** Retourne le stage si l'étudiant en est le titulaire, sinon AccessDeniedException. */
    Stage verifierEtudiant(Long stageId, Long etudiantId);
}
