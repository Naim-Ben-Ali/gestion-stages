package tn.iit.gestionstages.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** Espace de l'étudiant stagiaire (URLs /etudiant/**, réservées au rôle ETUDIANT). */
@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantWebController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final ObservationService observationService;
    private final LivrableService livrableService;
    private final ReunionService reunionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long etudiantId = SecurityUtils.getCurrentUserId();

        // findByEtudiant est trié du plus récent au plus ancien ; on privilégie le stage actif s'il existe.
        List<Stage> stages = stageService.findByEtudiant(etudiantId);
        Stage stage = stageService.findStageActif(etudiantId)
                .orElse(stages.isEmpty() ? null : stages.get(0));

        model.addAttribute("stages", stages);
        model.addAttribute("stage", stage);
        model.addAttribute("reunions", reunionService.findProchainesParEtudiant(etudiantId));

        if (stage != null) {
            model.addAttribute("etapes", etapeService.findByStage(stage.getId()));
            model.addAttribute("observations", observationService.findByStage(stage.getId()));
            model.addAttribute("livrables", livrableService.findByStage(stage.getId()));
        }
        return "etudiant/dashboard";
    }
}
