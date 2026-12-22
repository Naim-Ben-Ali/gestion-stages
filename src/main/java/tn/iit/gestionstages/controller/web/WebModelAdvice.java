package tn.iit.gestionstages.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import tn.iit.gestionstages.security.UtilisateurPrincipal;

/**
 * Ajoute à toutes les vues Thymeleaf de l'interface SSR :
 *   - "me"       : l'utilisateur connecté (null si anonyme) → ${me.nomComplet}
 *   - "roleName" : "ADMIN", "ENSEIGNANT" ou "ETUDIANT" (chaîne vide si anonyme) → barre de navigation
 *
 * Limité au package controller.web : l'API REST n'est pas concernée.
 */
@ControllerAdvice(basePackages = "tn.iit.gestionstages.controller.web")
public class WebModelAdvice {

    @ModelAttribute("me")
    public UtilisateurPrincipal utilisateurConnecte(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UtilisateurPrincipal principal) {
            return principal;
        }
        return null;
    }

    @ModelAttribute("roleName")
    public String roleConnecte(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UtilisateurPrincipal principal) {
            return principal.getRole().name();
        }
        return "";
    }
}
