package tn.iit.gestionstages.controller.web;

import org.springframework.validation.BindingResult;

/** Petits utilitaires partagés par les contrôleurs de l'interface SSR. */
final class WebUtils {

    private static final int MOT_DE_PASSE_MIN = 8;
    private static final int MOT_DE_PASSE_MAX = 72;   // limite de BCrypt

    private WebUtils() {
    }

    /** Texte saisi dans un formulaire : une chaîne vide ou blanche devient null, sinon on retire les espaces autour. */
    static String nullSiVide(String texte) {
        return (texte == null || texte.isBlank()) ? null : texte.trim();
    }

    /**
     * Contrôle le mot de passe initial saisi à la création d'un compte et signale l'erreur sur le champ "motDePasse".
     * (Le service vérifie aussi la longueur minimale ; ici on évite un aller-retour et on affiche l'erreur sous le champ.)
     */
    static void verifierMotDePasseInitial(BindingResult result, String motDePasse) {
        if (motDePasse == null || motDePasse.isBlank()) {
            result.rejectValue("motDePasse", "motDePasse.requis", "Le mot de passe est obligatoire");
        } else if (motDePasse.length() < MOT_DE_PASSE_MIN || motDePasse.length() > MOT_DE_PASSE_MAX) {
            result.rejectValue("motDePasse", "motDePasse.longueur",
                    "Le mot de passe doit contenir entre " + MOT_DE_PASSE_MIN + " et " + MOT_DE_PASSE_MAX + " caractères");
        }
    }
}
