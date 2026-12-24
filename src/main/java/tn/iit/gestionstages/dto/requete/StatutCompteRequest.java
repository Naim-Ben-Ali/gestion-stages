package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotNull;

public record StatutCompteRequest(
        @NotNull(message = "L'état du compte est obligatoire")
        Boolean actif
) {
}
