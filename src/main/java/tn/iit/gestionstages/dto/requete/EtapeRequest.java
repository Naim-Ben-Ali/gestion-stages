package tn.iit.gestionstages.dto.requete;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.EtapeStage;

public record EtapeRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @NotNull(message = "L'ordre est obligatoire")
        @Min(value = 1, message = "L'ordre doit être supérieur ou égal à 1")
        Integer ordre,

        @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
        String description,

        LocalDate dateEcheance
) {
    public EtapeStage versEntite() {
        EtapeStage etape = new EtapeStage();
        etape.setTitre(titre.trim());
        etape.setOrdre(ordre);
        etape.setDescription(Champs.nullSiVide(description));
        etape.setDateEcheance(dateEcheance);
        return etape;
    }
}
