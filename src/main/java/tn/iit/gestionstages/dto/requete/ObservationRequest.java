package tn.iit.gestionstages.dto.requete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.enums.TypeObservation;

/** reunionId est facultatif et n'est lu qu'à la création. */
public record ObservationRequest(
        @NotNull(message = "Le type est obligatoire")
        TypeObservation type,

        @NotBlank(message = "Le contenu est obligatoire")
        @Size(max = 2000, message = "Le contenu ne doit pas dépasser 2000 caractères")
        String contenu,

        Long reunionId
) {
    public Observation versEntite() {
        Observation observation = new Observation();
        observation.setType(type);
        observation.setContenu(contenu.trim());
        return observation;
    }
}
