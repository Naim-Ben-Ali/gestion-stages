package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.statistiques.StatistiquesStages;

/** Tableau de bord de l'administrateur. */
public interface StatistiquesService {

    StatistiquesStages getStatistiques();
}
