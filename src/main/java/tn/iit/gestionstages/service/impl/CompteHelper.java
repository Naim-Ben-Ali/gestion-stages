package tn.iit.gestionstages.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Règles communes à tous les comptes (étudiants, enseignants) : email unique, mot de passe haché.
 * Évite de dupliquer ce code dans EtudiantServiceImpl et EnseignantServiceImpl.
 */
@Component
@RequiredArgsConstructor
public class CompteHelper {

    public static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public String normaliserEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }

    /** idExclu = null pour une création, id de l'utilisateur pour une modification. */
    public void verifierEmailDisponible(String email, Long idExclu) {
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("L'email est obligatoire");
        }
        boolean pris = (idExclu == null)
                ? utilisateurRepository.existsByEmailIgnoreCase(email.trim())
                : utilisateurRepository.existsByEmailIgnoreCaseAndIdNot(email.trim(), idExclu);
        if (pris) {
            throw new DuplicateResourceException("Un compte existe déjà avec l'email " + email.trim());
        }
    }

    public String encoderMotDePasse(String motDePasseEnClair) {
        if (motDePasseEnClair == null || motDePasseEnClair.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new BusinessRuleException(
                    "Le mot de passe doit contenir au moins " + LONGUEUR_MIN_MOT_DE_PASSE + " caractères");
        }
        return passwordEncoder.encode(motDePasseEnClair);
    }

    /** Mot-clé de recherche vide → on retourne la liste complète. */
    public static boolean estVide(String motCle) {
        return motCle == null || motCle.isBlank();
    }
}
