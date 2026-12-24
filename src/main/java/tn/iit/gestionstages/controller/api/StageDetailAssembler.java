package tn.iit.gestionstages.controller.api;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.dto.reponse.EtapeResponse;
import tn.iit.gestionstages.dto.reponse.LivrableResponse;
import tn.iit.gestionstages.dto.reponse.ObservationResponse;
import tn.iit.gestionstages.dto.reponse.ReunionResponse;
import tn.iit.gestionstages.dto.reponse.StageDetailResponse;
import tn.iit.gestionstages.dto.reponse.StageResponse;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;

/**
 * Construit la vue complète d'un stage, commune aux trois rôles.
 * Le contrôle d'accès est fait AVANT, par le contrôleur qui fournit le stage.
 */
@Component
@RequiredArgsConstructor
class StageDetailAssembler {

    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    StageDetailResponse assembler(Stage stage) {
        Long id = stage.getId();
        return new StageDetailResponse(
                StageResponse.from(stage),
                etapeService.findByStage(id).stream().map(EtapeResponse::from).toList(),
                reunionService.findByStage(id).stream().map(ReunionResponse::from).toList(),
                observationService.findByStage(id).stream().map(ObservationResponse::from).toList(),
                livrableService.findByStage(id).stream().map(LivrableResponse::from).toList());
    }
}
