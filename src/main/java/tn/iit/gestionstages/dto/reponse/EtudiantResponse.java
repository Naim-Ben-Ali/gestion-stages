package tn.iit.gestionstages.dto.reponse;

import tn.iit.gestionstages.entity.Etudiant;

/** Étudiant renvoyé en JSON (jamais le mot de passe, même haché). */
public record EtudiantResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String matricule,
        String filiere,
        String niveau,
        boolean actif
) {
    public static EtudiantResponse from(Etudiant e) {
        return new EtudiantResponse(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getTelephone(),
                e.getMatricule(), e.getFiliere(), e.getNiveau(), e.isActif());
    }
}
