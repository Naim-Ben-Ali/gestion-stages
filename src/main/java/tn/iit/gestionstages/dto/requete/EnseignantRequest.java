package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Enseignant;

/** Corps JSON de création / modification d'un enseignant. */
public record EnseignantRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 80, message = "Le nom ne doit pas dépasser 80 caractères")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 80, message = "Le prénom ne doit pas dépasser 80 caractères")
        String prenom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide")
        @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
        String email,

        @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
        String telephone,

        /* Création uniquement (ignoré en modification). */
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
        String motDePasse,

        @Size(max = 60, message = "Le grade ne doit pas dépasser 60 caractères")
        String grade,

        @Size(max = 100, message = "Le département ne doit pas dépasser 100 caractères")
        String departement
) {
    public Enseignant versEntite() {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(nom.trim());
        enseignant.setPrenom(prenom.trim());
        enseignant.setEmail(email.trim());
        enseignant.setTelephone(Champs.nullSiVide(telephone));
        enseignant.setGrade(Champs.nullSiVide(grade));
        enseignant.setDepartement(Champs.nullSiVide(departement));
        return enseignant;
    }
}
