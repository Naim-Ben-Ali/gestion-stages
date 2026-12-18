package tn.iit.gestionstages.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Interface SSR : après une connexion réussie par formulaire, redirige chaque acteur vers son tableau de bord.
 */
@Component
public class RoleBasedSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Override
    protected String determineTargetUrl(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            switch (authority.getAuthority()) {
                case "ROLE_ADMIN":
                    return "/admin/dashboard";
                case "ROLE_ENSEIGNANT":
                    return "/enseignant/dashboard";
                case "ROLE_ETUDIANT":
                    return "/etudiant/dashboard";
                default:
                    break;
            }
        }
        return "/";
    }
}
