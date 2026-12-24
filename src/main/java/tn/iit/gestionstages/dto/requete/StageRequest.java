package tn.iit.gestionstages.dto.requete;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Stage;

/**
 * Corps JSON de création / modification d'un stage.
 * etudiantId n'est lu qu'à la création : un stage ne change pas de titulaire.
 */
public record StageRequest(
        @NotBlank(message = "Le sujet est obligatoire")
        @Size(max = 200, message = "Le sujet ne doit pas dépasser 200 caractères")
        String sujet,

        @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
        String description,

        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        @NotNull(message = "L'entreprise est obligatoire")
        Long entrepriseId,

        Long etudiantId
) {
    public Stage versEntite() {
        Stage stage = new Stage();
        stage.setSujet(sujet.trim());
        stage.setDescription(Champs.nullSiVide(description));
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);
        return stage;
    }
}
