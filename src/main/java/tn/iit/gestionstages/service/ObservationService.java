package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.enums.TypeObservation;

import java.util.List;

/** Observations et recommandations (l'encadrant écrit, l'étudiant consulte). */
public interface ObservationService {

    List<Observation> findByStage(Long stageId);

    List<Observation> findByStageEtType(Long stageId, TypeObservation type);

    Observation findById(Long id);

    /**
     * Ajoute une observation sur un stage encadré par cet enseignant.
     * reunionId est optionnel (null) : la réunion doit appartenir au même stage.
     */
    Observation ajouter(Long stageId, Observation observation, Long enseignantId, Long reunionId);

    /** Seul l'auteur peut modifier son observation. */
    Observation modifier(Long observationId, Observation donnees, Long enseignantId);

    /** Seul l'auteur peut supprimer son observation. */
    void supprimer(Long observationId, Long enseignantId);
}
