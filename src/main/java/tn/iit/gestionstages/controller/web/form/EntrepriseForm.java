package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : création / modification d'une entreprise d'accueil. */
@Getter
@Setter
@NoArgsConstructor
public class EntrepriseForm {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
    private String nom;

    @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
    private String secteur;

    @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
    private String adresse;

    @Email(message = "L'email n'est pas valide")
    @Size(max = 150, message = "L'email ne doit pas dépasser 150 caractères")
    private String emailContact;

    @Size(max = 20, message = "Le téléphone ne doit pas dépasser 20 caractères")
    private String telephone;

    @Size(max = 150, message = "Le nom du tuteur ne doit pas dépasser 150 caractères")
    private String tuteurEntreprise;
}
