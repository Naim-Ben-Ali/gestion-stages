package tn.iit.gestionstages.dto.reponse;

import tn.iit.gestionstages.entity.Enseignant;

/** Enseignant renvoyé en JSON (jamais le mot de passe, même haché). */
public record EnseignantResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String grade,
        String departement,
        boolean actif
) {
    public static EnseignantResponse from(Enseignant e) {
        return new EnseignantResponse(e.getId(), e.getNom(), e.getPrenom(), e.getEmail(), e.getTelephone(),
                e.getGrade(), e.getDepartement(), e.isActif());
    }
}
