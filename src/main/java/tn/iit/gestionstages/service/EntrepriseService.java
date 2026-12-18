package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Entreprise;

import java.util.List;

/** Gestion des entreprises d'accueil (acteur : administrateur). */
public interface EntrepriseService {

    List<Entreprise> findAll();

    Entreprise findById(Long id);

    List<Entreprise> rechercher(String motCle);

    /** Le nom doit être unique (insensible à la casse). */
    Entreprise creer(Entreprise entreprise);

    Entreprise modifier(Long id, Entreprise donnees);

    /** Refusé si l'entreprise accueille ou a accueilli des stages. */
    void supprimer(Long id);
}
