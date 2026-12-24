package tn.iit.gestionstages.dto.reponse;

import java.util.List;

/** Page complète d'un stage : le front la charge en un seul appel HTTP. */
public record StageDetailResponse(
        StageResponse stage,
        List<EtapeResponse> etapes,
        List<ReunionResponse> reunions,
        List<ObservationResponse> observations,
        List<LivrableResponse> livrables
) {
}
