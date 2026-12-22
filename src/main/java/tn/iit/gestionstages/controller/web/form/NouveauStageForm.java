package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : création d'un stage. L'encadrant peut être affecté tout de suite ou plus tard. */
@Getter
@Setter
@NoArgsConstructor
public class NouveauStageForm extends StageForm {

    @NotNull(message = "L'étudiant est obligatoire")
    private Long etudiantId;

    /** Facultatif : si renseigné, le stage passe directement « en cours ». */
    private Long encadrantId;
}
