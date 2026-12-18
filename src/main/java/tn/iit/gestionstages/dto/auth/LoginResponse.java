package tn.iit.gestionstages.dto.auth;

/**
 * Réponse de POST /api/auth/login.
 * Le client CSR stocke accessToken et l'envoie ensuite dans "Authorization: Bearer <accessToken>".
 */
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UtilisateurInfo utilisateur
) {
}
