package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.enums.Role;

/**
 * Repository polymorphe : retourne des Administrateur, Enseignant ou Etudiant selon la ligne.
 * Utilisé par l'authentification (recherche par email).
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /** Pour la modification : l'email est-il déjà pris par un AUTRE utilisateur ? */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Utilisateur> findByRole(Role role);

    long countByRole(Role role);
}
