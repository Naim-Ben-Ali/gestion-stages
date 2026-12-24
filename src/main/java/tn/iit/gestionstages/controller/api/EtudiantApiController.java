package tn.iit.gestionstages.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.dto.reponse.EtapeResponse;
import tn.iit.gestionstages.dto.reponse.LivrableResponse;
import tn.iit.gestionstages.dto.reponse.ReunionResponse;
import tn.iit.gestionstages.dto.reponse.StageDetailResponse;
import tn.iit.gestionstages.dto.reponse.StageResponse;
import tn.iit.gestionstages.dto.requete.AvancementRequest;
import tn.iit.gestionstages.dto.requete.LivrableRequest;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** API de l'étudiant stagiaire : consulter son stage, déclarer l'avancement, gérer ses livrables. */
@RestController
@RequestMapping("/api/etudiant")
@PreAuthorize("hasRole('ETUDIANT')")
@RequiredArgsConstructor
public class EtudiantApiController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final LivrableService livrableService;
    private final StageDetailAssembler detailAssembler;

    // ------------------------- Consultation -------------------------

    /** Tous les stages de l'étudiant connecté, du plus récent au plus ancien. */
    @GetMapping("/stages")
    public List<StageResponse> mesStages() {
        return stageService.findByEtudiant(moi()).stream().map(StageResponse::from).toList();
    }

    @GetMapping("/stages/{id}")
    public StageDetailResponse consulterStage(@PathVariable Long id) {
        return detailAssembler.assembler(stageService.verifierEtudiant(id, moi()));
    }

    @GetMapping("/reunions/prochaines")
    public List<ReunionResponse> prochainesReunions() {
        return reunionService.findProchainesParEtudiant(moi()).stream().map(ReunionResponse::from).toList();
    }

    // ------------------------- Avancement -------------------------

    @PutMapping("/etapes/{id}/avancement")
    public EtapeResponse declarerAvancement(@PathVariable Long id, @Valid @RequestBody AvancementRequest requete) {
        return EtapeResponse.from(
                etapeService.declarerAvancement(id, moi(), requete.avancement(), requete.commentaire()));
    }

    // ------------------------- Livrables -------------------------

    @PostMapping("/stages/{stageId}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableResponse deposerLivrable(@PathVariable Long stageId, @Valid @RequestBody LivrableRequest requete) {
        return LivrableResponse.from(
                livrableService.deposer(stageId, requete.versEntite(), moi(), requete.etapeId()));
    }

    @PutMapping("/livrables/{id}")
    public LivrableResponse modifierLivrable(@PathVariable Long id, @Valid @RequestBody LivrableRequest requete) {
        return LivrableResponse.from(livrableService.modifier(id, requete.versEntite(), moi()));
    }

    @DeleteMapping("/livrables/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerLivrable(@PathVariable Long id) {
        livrableService.supprimer(id, moi());
    }

    private Long moi() {
        return SecurityUtils.getCurrentUserId();
    }
}
