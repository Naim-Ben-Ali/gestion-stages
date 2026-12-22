package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : création / modification d'un étudiant par l'administrateur. */
@Getter
@Setter
@NoArgsConstructor
public class EtudiantForm extends CompteForm {

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 20, message = "Le matricule ne doit pas dépasser 20 caractères")
    private String matricule;

    @Size(max = 100, message = "La filière ne doit pas dépasser 100 caractères")
    private String filiere;

    @Size(max = 30, message = "Le niveau ne doit pas dépasser 30 caractères")
    private String niveau;
}
