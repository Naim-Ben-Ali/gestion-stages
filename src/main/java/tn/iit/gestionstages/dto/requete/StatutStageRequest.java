package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotNull;
import tn.iit.gestionstages.enums.StatutStage;

public record StatutStageRequest(
        @NotNull(message = "Le statut est obligatoire")
        StatutStage statut
) {
}
