package tn.iit.gestionstages.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie : AFFECTE → EN_COURS → TERMINE → VALIDE.
 */
public enum StatutStage {
    AFFECTE,   // stage créé, en attente d'un encadrant
    EN_COURS,  // encadrant affecté, suivi en cours
    TERMINE,   // période de stage terminée
    VALIDE;    // stage validé (toutes les étapes validées) : plus aucune modification

    /** Statuts d'un stage "actif" : un étudiant ne peut en avoir qu'un seul à la fois. */
    public static Set<StatutStage> actifs() {
        return EnumSet.of(AFFECTE, EN_COURS);
    }

    /** Un stage TERMINE ou VALIDE ne peut plus être modifié (sujet, dates, encadrant…). */
    public boolean isCloture() {
        return this == TERMINE || this == VALIDE;
    }
}
