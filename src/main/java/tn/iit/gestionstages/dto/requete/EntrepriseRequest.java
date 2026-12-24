package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Entreprise;

/** Corps JSON de création / modification d'une entreprise. */
public record EntrepriseRequest(
        @NotBlank(message = "Le nom de l'entreprise est obligatoire")
        @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
        String nom,

        @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
        String secteur,

        @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
        String adresse,

        @Email(message = "L'email n'est pas valide")
        @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
        String emailContact,

        @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
        String telephone,

        @Size(max = 150, message = "Le nom du tuteur ne doit pas dépasser 150 caractères")
        String tuteurEntreprise
) {
    public Entreprise versEntite() {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(nom.trim());
        entreprise.setSecteur(Champs.nullSiVide(secteur));
        entreprise.setAdresse(Champs.nullSiVide(adresse));
        entreprise.setEmailContact(Champs.nullSiVide(emailContact));
        entreprise.setTelephone(Champs.nullSiVide(telephone));
        entreprise.setTuteurEntreprise(Champs.nullSiVide(tuteurEntreprise));
        return entreprise;
    }
}
