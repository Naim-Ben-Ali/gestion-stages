package tn.iit.gestionstages.controller.web;

import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Page de suivi d'un stage pour l'enseignant encadrant : informations, étapes, réunions,
 * observations et livrables. Les actions (valider, planifier, observer…) partent de cette page.
 */
@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantStageWebController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    @GetMapping("/stages/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // Lève AccessDeniedException (→ page "Accès refusé") si ce n'est pas un stage de cet encadrant.
        Stage stage = stageService.verifierEncadrant(id, SecurityUtils.getCurrentUserId());

        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapeService.findByStage(id));
        model.addAttribute("reunions", reunionService.findByStage(id));
        model.addAttribute("observations", observationService.findByStage(id));
        model.addAttribute("livrables", livrableService.findByStage(id));
        model.addAttribute("now", LocalDateTime.now());
        return "enseignant/stage";
    }
}
