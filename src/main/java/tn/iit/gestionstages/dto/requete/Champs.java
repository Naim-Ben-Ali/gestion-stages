package tn.iit.gestionstages.dto.requete;

/** Nettoyage des champs texte reçus en JSON. */
final class Champs {

    private Champs() {
    }

    /** Champ facultatif : une chaîne vide est enregistrée comme NULL en base. */
    static String nullSiVide(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
