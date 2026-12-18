package tn.iit.gestionstages.service;

import tn.iit.gestionstages.entity.Livrable;

import java.util.List;

/** Livrables déposés sous forme de liens (acteur : étudiant ; l'encadrant consulte). */
public interface LivrableService {

    List<Livrable> findByStage(Long stageId);

    Livrable findById(Long id);

    /**
     * L'étudiant dépose un lien vers son livrable.
     * etapeId est optionnel (null) : l'étape doit appartenir au même stage.
     */
    Livrable deposer(Long stageId, Livrable livrable, Long etudiantId, Long etapeId);

    Livrable modifier(Long livrableId, Livrable donnees, Long etudiantId);

    void supprimer(Long livrableId, Long etudiantId);
}
