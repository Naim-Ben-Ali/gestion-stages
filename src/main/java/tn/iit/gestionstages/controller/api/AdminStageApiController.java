package tn.iit.gestionstages.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.dto.reponse.StageDetailResponse;
import tn.iit.gestionstages.dto.reponse.StageResponse;
import tn.iit.gestionstages.dto.requete.EncadrantRequest;
import tn.iit.gestionstages.dto.requete.StageRequest;
import tn.iit.gestionstages.dto.requete.StatutStageRequest;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.service.StageService;

/**
 * API administrateur : consultation et cycle de vie des stages.
 * L'affectation de l'encadrant est une ressource à part (PUT /{id}/encadrant) : elle fait passer
 * le stage de AFFECTE à EN_COURS.
 */
@RestController
@RequestMapping("/api/admin/stages")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminStageApiController {

    private final StageService stageService;
    private final StageDetailAssembler detailAssembler;

    /** Filtres facultatifs ; sansEncadrant est prioritaire sur statut. */
    @GetMapping
    public List<StageResponse> lister(@RequestParam(required = false) StatutStage statut,
                                      @RequestParam(defaultValue = "false") boolean sansEncadrant) {
        List<Stage> stages;
        if (sansEncadrant) {
            stages = stageService.findSansEncadrant();
        } else if (statut != null) {
            stages = stageService.findByStatut(statut);
        } else {
            stages = stageService.findAll();
        }
        return stages.stream().map(StageResponse::from).toList();
    }

    @GetMapping("/{id}")
    public StageDetailResponse consulter(@PathVariable Long id) {
        return detailAssembler.assembler(stageService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageResponse creer(@Valid @RequestBody StageRequest requete) {
        if (requete.etudiantId() == null) {
            throw new BusinessRuleException("L'étudiant est obligatoire");
        }
        return StageResponse.from(
                stageService.creer(requete.versEntite(), requete.etudiantId(), requete.entrepriseId()));
    }

    @PutMapping("/{id}")
    public StageResponse modifier(@PathVariable Long id, @Valid @RequestBody StageRequest requete) {
        return StageResponse.from(stageService.modifier(id, requete.versEntite(), requete.entrepriseId()));
    }

    @PutMapping("/{id}/encadrant")
    public StageResponse affecterEncadrant(@PathVariable Long id, @Valid @RequestBody EncadrantRequest requete) {
        return StageResponse.from(stageService.affecterEncadrant(id, requete.enseignantId()));
    }

    @PatchMapping("/{id}/statut")
    public StageResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutStageRequest requete) {
        return StageResponse.from(stageService.changerStatut(id, requete.statut()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
    }
}
