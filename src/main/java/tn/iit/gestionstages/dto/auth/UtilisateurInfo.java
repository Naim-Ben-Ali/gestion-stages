package tn.iit.gestionstages.dto.auth;

import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.enums.Role;

/** Informations publiques de l'utilisateur connecté (jamais le mot de passe). */
public record UtilisateurInfo(
        Long id,
        String email,
        String nom,
        String prenom,
        Role role
) {
    public static UtilisateurInfo from(Utilisateur u) {
        return new UtilisateurInfo(u.getId(), u.getEmail(), u.getNom(), u.getPrenom(), u.getRole());
    }
}
