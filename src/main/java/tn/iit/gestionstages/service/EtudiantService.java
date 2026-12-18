package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Etudiant;

import java.util.List;

/** Gestion des étudiants (acteur : administrateur). */
public interface EtudiantService {

    List<Etudiant> findAll();

    Etudiant findById(Long id);

    /** Recherche par nom, prénom, email ou matricule. Mot-clé vide → tous les étudiants. */
    List<Etudiant> rechercher(String motCle);

    /** Étudiants sans stage en cours (AFFECTE ou EN_COURS) : candidats à un nouveau stage. */
    List<Etudiant> findSansStageActif();

    /** Étudiants encadrés par un enseignant ("Consulter les étudiants affectés"). */
    List<Etudiant> findByEncadrant(Long enseignantId);

    /** Crée le compte : vérifie l'unicité email/matricule et hache le mot de passe. */
    Etudiant creer(Etudiant etudiant, String motDePasseEnClair);

    /** Met à jour les informations (pas le mot de passe, pas le rôle). */
    Etudiant modifier(Long id, Etudiant donnees);

    /** Active ou désactive le compte (un compte désactivé ne peut plus se connecter). */
    void changerStatutCompte(Long id, boolean actif);

    /** Refusé si l'étudiant a déjà des stages : désactiver le compte à la place. */
    void supprimer(Long id);
}
