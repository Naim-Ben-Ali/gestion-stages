package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.ReunionSuivi;

import java.util.List;

/** Réunions de suivi (acteur : enseignant encadrant ; l'étudiant consulte). */
public interface ReunionService {

    List<ReunionSuivi> findByStage(Long stageId);

    ReunionSuivi findById(Long id);

    List<ReunionSuivi> findProchainesParEncadrant(Long enseignantId);

    List<ReunionSuivi> findProchainesParEtudiant(Long etudiantId);

    /** Planifie une réunion sur un stage encadré par cet enseignant. */
    ReunionSuivi planifier(Long stageId, ReunionSuivi reunion, Long enseignantId);

    ReunionSuivi modifier(Long reunionId, ReunionSuivi donnees, Long enseignantId);

    /** Le compte rendu ne peut être saisi qu'une fois la réunion passée. */
    ReunionSuivi ajouterCompteRendu(Long reunionId, String compteRendu, Long enseignantId);

    /** Seules les réunions à venir peuvent être supprimées (annulées). */
    void supprimer(Long reunionId, Long enseignantId);
}
