package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** L'étudiant déclare son avancement (100 % = étape terminée, à valider par l'encadrant). */
public record AvancementRequest(
        @NotNull(message = "L'avancement est obligatoire")
        @Min(value = 0, message = "L'avancement doit être compris entre 0 et 100")
        @Max(value = 100, message = "L'avancement doit être compris entre 0 et 100")
        Integer avancement,

        @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
        String commentaire
) {
}
