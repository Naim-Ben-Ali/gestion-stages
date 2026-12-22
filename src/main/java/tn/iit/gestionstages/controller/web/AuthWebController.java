package tn.iit.gestionstages.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.security.UtilisateurPrincipal;

/**
 * Pages publiques de l'interface SSR : accueil, connexion, accès refusé.
 * Le traitement du formulaire de connexion (POST /login) est fait par Spring Security.
 */
@Controller
public class AuthWebController {

    /** Racine du site : chaque acteur est envoyé vers son tableau de bord, sinon vers la connexion. */
    @GetMapping("/")
    public String accueil(Authentication authentication) {
        return "redirect:" + destination(authentication);
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        // Déjà connecté : inutile d'afficher le formulaire.
        if (estConnecte(authentication)) {
            return "redirect:" + destination(authentication);
        }
        return "login";
    }

    @GetMapping("/acces-refuse")
    public String accesRefuse() {
        return "error/acces-refuse";
    }

    private boolean estConnecte(Authentication authentication) {
        return authentication != null && authentication.getPrincipal() instanceof UtilisateurPrincipal;
    }

    private String destination(Authentication authentication) {
        if (!estConnecte(authentication)) {
            return "/login";
        }
        UtilisateurPrincipal principal = (UtilisateurPrincipal) authentication.getPrincipal();
        return switch (principal.getRole()) {
            case ADMIN -> "/admin/dashboard";
            case ENSEIGNANT -> "/enseignant/dashboard";
            case ETUDIANT -> "/etudiant/dashboard";
        };
    }
}
