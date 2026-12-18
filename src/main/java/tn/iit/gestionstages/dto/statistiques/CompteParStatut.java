package tn.iit.gestionstages.dto.statistiques;

import tn.iit.gestionstages.enums.StatutStage;

/** Résultat de GROUP BY statut. */
public record CompteParStatut(StatutStage statut, Long total) {
}
