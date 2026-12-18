package tn.iit.gestionstages.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Récupère l'utilisateur connecté, quel que soit le canal :
 *  - SSR (session + formulaire) → le principal est un UtilisateurPrincipal
 *  - CSR (API REST + JWT)       → le principal est un Jwt
 *
 * Utilisé dans les services pour les règles du type "seul l'encadrant affecté peut valider".
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("Aucun utilisateur connecté");
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof UtilisateurPrincipal up) {
            return up.getId();
        }
        if (principal instanceof Jwt jwt) {
            Object uid = jwt.getClaims().get(JwtService.CLAIM_UID);
            if (uid instanceof Number n) {
                return n.longValue();
            }
        }
        throw new AuthenticationCredentialsNotFoundException("Utilisateur connecté non reconnu");
    }

    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
