package tn.iit.gestionstages.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Génère les tokens JWT envoyés au client CSR après connexion.
 * Contenu du token : sub = email, uid = id, roles = [ADMIN|ENSEIGNANT|ETUDIANT], nom = nom complet.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String CLAIM_UID = "uid";
    public static final String CLAIM_ROLES = "roles";

    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.expiration-minutes:60}")
    private long expirationMinutes;

    public String genererToken(UtilisateurPrincipal principal) {
        Instant maintenant = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gestion-stages")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(expirationMinutes, ChronoUnit.MINUTES))
                .subject(principal.getUsername())
                .claim(CLAIM_UID, principal.getId())
                .claim(CLAIM_ROLES, List.of(principal.getRole().name()))
                .claim("nom", principal.getNomComplet())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    /** Durée de validité en secondes (renvoyée au client). */
    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
