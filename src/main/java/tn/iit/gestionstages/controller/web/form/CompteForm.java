package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Champs communs aux comptes créés par l'administrateur (étudiants et enseignants).
 * Le mot de passe n'est demandé qu'à la création ; sa validité est contrôlée dans le contrôleur
 * (il est absent du formulaire de modification).
 */
@Getter
@Setter
@NoArgsConstructor
public class CompteForm {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 80, message = "Le nom ne doit pas dépasser 80 caractères")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 80, message = "Le prénom ne doit pas dépasser 80 caractères")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    private String email;

    @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
    private String telephone;

    /** Mot de passe initial (création uniquement). */
    private String motDePasse;
}
