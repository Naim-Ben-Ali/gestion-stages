package tn.iit.gestionstages.dto.requete;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.ReunionSuivi;
import tn.iit.gestionstages.enums.ModeReunion;

public record ReunionRequest(
        @NotNull(message = "La date et l'heure sont obligatoires")
        LocalDateTime dateReunion,

        @NotNull(message = "Le mode de la réunion est obligatoire")
        ModeReunion mode,

        @Size(max = 255, message = "Le lieu ne doit pas dépasser 255 caractères")
        String lieu,

        @Size(max = 1000, message = "L'ordre du jour ne doit pas dépasser 1000 caractères")
        String ordreDuJour
) {
    public ReunionSuivi versEntite() {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateReunion(dateReunion);
        reunion.setMode(mode);
        reunion.setLieu(Champs.nullSiVide(lieu));
        reunion.setOrdreDuJour(Champs.nullSiVide(ordreDuJour));
        return reunion;
    }
}
