package tn.iit.gestionstages.controller.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulaire SSR : dépôt ou modification d'un livrable (on dépose un lien, pas un fichier). */
@Getter
@Setter
@NoArgsConstructor
public class LivrableForm {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    private String titre;

    @NotBlank(message = "Le lien est obligatoire")
    @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères")
    @Pattern(regexp = "^\\s*https?://\\S+\\s*$", message = "Le lien doit commencer par http:// ou https://")
    private String lien;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    /** Étape à laquelle le livrable se rattache (facultatif). */
    private Long etapeId;
}
