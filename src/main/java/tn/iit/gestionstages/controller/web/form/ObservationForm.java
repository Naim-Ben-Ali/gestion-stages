package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.iit.gestionstages.enums.TypeObservation;

/** Formulaire SSR : l'encadrant ajoute une observation ou une recommandation. */
@Getter
@Setter
@NoArgsConstructor
public class ObservationForm {

    @NotNull(message = "Le type est obligatoire")
    private TypeObservation type = TypeObservation.OBSERVATION;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 2000, message = "Le contenu ne doit pas dépasser 2000 caractères")
    private String contenu;

    /** Réunion à laquelle l'observation se rattache (facultatif). */
    private Long reunionId;
}
