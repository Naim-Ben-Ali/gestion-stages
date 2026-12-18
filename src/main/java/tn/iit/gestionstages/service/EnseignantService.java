package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Enseignant;

import java.util.List;

/** Gestion des enseignants (acteur : administrateur). */
public interface EnseignantService {

    List<Enseignant> findAll();

    /** Enseignants actifs : ceux qu'on peut affecter comme encadrants. */
    List<Enseignant> findActifs();

    Enseignant findById(Long id);

    List<Enseignant> rechercher(String motCle);

    Enseignant creer(Enseignant enseignant, String motDePasseEnClair);

    Enseignant modifier(Long id, Enseignant donnees);

    void changerStatutCompte(Long id, boolean actif);

    /** Refusé si l'enseignant encadre ou a encadré des stages. */
    void supprimer(Long id);
}
