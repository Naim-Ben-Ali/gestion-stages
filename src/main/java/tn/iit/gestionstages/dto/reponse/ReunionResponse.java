package tn.iit.gestionstages.dto.reponse;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.ReunionSuivi;
import tn.iit.gestionstages.enums.ModeReunion;

public record ReunionResponse(
        Long id,
        LocalDateTime dateReunion,
        ModeReunion mode,
        String lieu,
        String ordreDuJour,
        String compteRendu,
        Long stageId,
        String stageSujet,
        String etudiant
) {
    public static ReunionResponse from(ReunionSuivi r) {
        return new ReunionResponse(r.getId(), r.getDateReunion(), r.getMode(), r.getLieu(), r.getOrdreDuJour(),
                r.getCompteRendu(), r.getStage().getId(), r.getStage().getSujet(),
                r.getStage().getEtudiant().getNomComplet());
    }
}
