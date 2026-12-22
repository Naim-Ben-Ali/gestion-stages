package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : création / modification d'un enseignant par l'administrateur. */
@Getter
@Setter
@NoArgsConstructor
public class EnseignantForm extends CompteForm {

    @Size(max = 60, message = "Le grade ne doit pas dépasser 60 caractères")
    private String grade;

    @Size(max = 100, message = "Le département ne doit pas dépasser 100 caractères")
    private String departement;
}
