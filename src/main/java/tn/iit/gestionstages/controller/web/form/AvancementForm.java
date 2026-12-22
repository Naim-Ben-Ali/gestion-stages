package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : l'étudiant déclare l'avancement d'une étape (100 % = étape terminée, à valider). */
@Getter
@Setter
@NoArgsConstructor
public class AvancementForm {

    @NotNull(message = "L'avancement est obligatoire")
    @Min(value = 0, message = "L'avancement doit être compris entre 0 et 100")
    @Max(value = 100, message = "L'avancement doit être compris entre 0 et 100")
    private Integer avancement;

    @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
    private String commentaire;
}
