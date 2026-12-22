package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : compte rendu d'une réunion qui a eu lieu. */
@Getter
@Setter
@NoArgsConstructor
public class CompteRenduForm {

    @NotBlank(message = "Le compte rendu ne peut pas être vide")
    @Size(max = 2000, message = "Le compte rendu ne doit pas dépasser 2000 caractères")
    private String compteRendu;
}
