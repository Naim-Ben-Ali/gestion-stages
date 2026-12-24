package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompteRenduRequest(
        @NotBlank(message = "Le compte rendu ne peut pas être vide")
        @Size(max = 2000, message = "Le compte rendu ne doit pas dépasser 2000 caractères")
        String compteRendu
) {
}
