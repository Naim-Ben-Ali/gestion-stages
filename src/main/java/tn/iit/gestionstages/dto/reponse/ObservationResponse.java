package tn.iit.gestionstages.dto.reponse;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.enums.TypeObservation;

public record ObservationResponse(
        Long id,
        TypeObservation type,
        String contenu,
        LocalDateTime dateCreation,
        Long auteurId,
        String auteur,
        Long reunionId
) {
    public static ObservationResponse from(Observation o) {
        return new ObservationResponse(o.getId(), o.getType(), o.getContenu(), o.getDateCreation(),
                o.getAuteur().getId(), o.getAuteur().getNomComplet(),
                o.getReunion() == null ? null : o.getReunion().getId());
    }
}
