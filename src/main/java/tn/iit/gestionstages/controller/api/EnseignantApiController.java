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
import tn.iit.gestionstages.dto.reponse.EtudiantResponse;
import tn.iit.gestionstages.dto.reponse.ObservationResponse;
import tn.iit.gestionstages.dto.reponse.ReunionResponse;
import tn.iit.gestionstages.dto.reponse.StageDetailResponse;
import tn.iit.gestionstages.dto.reponse.StageResponse;
import tn.iit.gestionstages.dto.requete.CommentaireRequest;
import tn.iit.gestionstages.dto.requete.CompteRenduRequest;
import tn.iit.gestionstages.dto.requete.EtapeRequest;
import tn.iit.gestionstages.dto.requete.ObservationRequest;
import tn.iit.gestionstages.dto.requete.ReunionRequest;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * API de l'enseignant encadrant. L'identifiant de l'enseignant vient toujours du token,
 * jamais de l'URL : chacun ne voit et ne modifie que les stages qu'il encadre.
 */
@RestController
@RequestMapping("/api/enseignant")
@PreAuthorize("hasRole('ENSEIGNANT')")
@RequiredArgsConstructor
public class EnseignantApiController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final StageDetailAssembler detailAssembler;

    // ------------------------- Consultation -------------------------

    @GetMapping("/etudiants")
    public List<EtudiantResponse> mesEtudiants() {
        return etudiantService.findByEncadrant(moi()).stream().map(EtudiantResponse::from).toList();
    }

    @GetMapping("/stages")
    public List<StageResponse> mesStages() {
        return stageService.findByEncadrant(moi()).stream().map(StageResponse::from).toList();
    }

    @GetMapping("/stages/{id}")
    public StageDetailResponse consulterStage(@PathVariable Long id) {
        return detailAssembler.assembler(stageService.verifierEncadrant(id, moi()));
    }

    @GetMapping("/etapes/a-valider")
    public List<EtapeResponse> etapesAValider() {
        return etapeService.findAValider(moi()).stream().map(EtapeResponse::from).toList();
    }

    @GetMapping("/reunions/prochaines")
    public List<ReunionResponse> prochainesReunions() {
        return reunionService.findProchainesParEncadrant(moi()).stream().map(ReunionResponse::from).toList();
    }

    // ------------------------- Étapes -------------------------

    @PostMapping("/stages/{stageId}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeResponse ajouterEtape(@PathVariable Long stageId, @Valid @RequestBody EtapeRequest requete) {
        return EtapeResponse.from(etapeService.ajouter(stageId, requete.versEntite(), moi()));
    }

    @PutMapping("/etapes/{id}")
    public EtapeResponse modifierEtape(@PathVariable Long id, @Valid @RequestBody EtapeRequest requete) {
        return EtapeResponse.from(etapeService.modifier(id, requete.versEntite(), moi()));
    }

    @DeleteMapping("/etapes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtape(@PathVariable Long id) {
        etapeService.supprimer(id, moi());
    }

    @PostMapping("/etapes/{id}/valider")
    public EtapeResponse validerEtape(@PathVariable Long id, @Valid @RequestBody CommentaireRequest requete) {
        return EtapeResponse.from(etapeService.valider(id, moi(), requete.commentaire()));
    }

    @PostMapping("/etapes/{id}/rejeter")
    public EtapeResponse rejeterEtape(@PathVariable Long id, @Valid @RequestBody CommentaireRequest requete) {
        return EtapeResponse.from(etapeService.rejeter(id, moi(), requete.commentaire()));
    }

    // ------------------------- Réunions -------------------------

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionResponse planifierReunion(@PathVariable Long stageId, @Valid @RequestBody ReunionRequest requete) {
        return ReunionResponse.from(reunionService.planifier(stageId, requete.versEntite(), moi()));
    }

    @PutMapping("/reunions/{id}")
    public ReunionResponse modifierReunion(@PathVariable Long id, @Valid @RequestBody ReunionRequest requete) {
        return ReunionResponse.from(reunionService.modifier(id, requete.versEntite(), moi()));
    }

    @PutMapping("/reunions/{id}/compte-rendu")
    public ReunionResponse saisirCompteRendu(@PathVariable Long id, @Valid @RequestBody CompteRenduRequest requete) {
        return ReunionResponse.from(reunionService.ajouterCompteRendu(id, requete.compteRendu(), moi()));
    }

    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long id) {
        reunionService.supprimer(id, moi());
    }

    // ------------------------- Observations et recommandations -------------------------

    @PostMapping("/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationResponse ajouterObservation(@PathVariable Long stageId,
                                                  @Valid @RequestBody ObservationRequest requete) {
        return ObservationResponse.from(
                observationService.ajouter(stageId, requete.versEntite(), moi(), requete.reunionId()));
    }

    @PutMapping("/observations/{id}")
    public ObservationResponse modifierObservation(@PathVariable Long id,
                                                   @Valid @RequestBody ObservationRequest requete) {
        return ObservationResponse.from(observationService.modifier(id, requete.versEntite(), moi()));
    }

    @DeleteMapping("/observations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerObservation(@PathVariable Long id) {
        observationService.supprimer(id, moi());
    }

    private Long moi() {
        return SecurityUtils.getCurrentUserId();
    }
}
