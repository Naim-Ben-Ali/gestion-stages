package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Etudiant;

/** Corps JSON de création / modification d'un étudiant. */
public record EtudiantRequest(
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

        @NotBlank(message = "Le matricule est obligatoire")
        @Size(max = 20, message = "Le matricule ne doit pas dépasser 20 caractères")
        String matricule,

        @Size(max = 100, message = "La filière ne doit pas dépasser 100 caractères")
        String filiere,

        @Size(max = 30, message = "Le niveau ne doit pas dépasser 30 caractères")
        String niveau
) {
    public Etudiant versEntite() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(nom.trim());
        etudiant.setPrenom(prenom.trim());
        etudiant.setEmail(email.trim());
        etudiant.setTelephone(Champs.nullSiVide(telephone));
        etudiant.setMatricule(matricule.trim());
        etudiant.setFiliere(Champs.nullSiVide(filiere));
        etudiant.setNiveau(Champs.nullSiVide(niveau));
        return etudiant;
    }
}
