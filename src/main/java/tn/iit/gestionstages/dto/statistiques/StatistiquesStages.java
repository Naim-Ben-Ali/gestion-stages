package tn.iit.gestionstages.dto.statistiques;

import tn.iit.gestionstages.enums.StatutStage;

import java.util.List;
import java.util.Map;

/**
 * Tableau de bord de l'administrateur ("Consulter les stages et leurs statistiques").
 * Construit par StatistiquesService, affiché par le contrôleur MVC (SSR) ou renvoyé en JSON (CSR).
 */
public record StatistiquesStages(
        long totalStages,
        Map<StatutStage, Long> stagesParStatut,
        long stagesSansEncadrant,
        List<CompteParLibelle> stagesParEntreprise,
        List<CompteParLibelle> stagesParEncadrant,
        long totalEtudiants,
        long etudiantsSansStageActif,
        long totalEnseignants,
        long totalEntreprises,
        long etapesEnAttenteValidation,
        double avancementMoyen
) {
}
