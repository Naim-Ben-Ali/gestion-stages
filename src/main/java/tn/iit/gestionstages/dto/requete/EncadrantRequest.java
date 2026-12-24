package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotNull;

public record EncadrantRequest(
        @NotNull(message = "L'enseignant est obligatoire")
        Long enseignantId
) {
}
