package tn.iit.gestionstages.dto.reponse;

import tn.iit.gestionstages.entity.Entreprise;

public record EntrepriseResponse(
        Long id,
        String nom,
        String secteur,
        String adresse,
        String emailContact,
        String telephone,
        String tuteurEntreprise
) {
    public static EntrepriseResponse from(Entreprise e) {
        return new EntrepriseResponse(e.getId(), e.getNom(), e.getSecteur(), e.getAdresse(),
                e.getEmailContact(), e.getTelephone(), e.getTuteurEntreprise());
    }
}
