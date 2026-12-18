package tn.iit.gestionstages.dto.statistiques;

/** Résultat d'un GROUP BY : un libellé (entreprise, encadrant…) et un nombre de stages. */
public record CompteParLibelle(String libelle, Long total) {
}
