package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** Espace de l'enseignant encadrant (URLs /enseignant/**, réservées au rôle ENSEIGNANT). */
@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantWebController {

    private final StageService stageService;
    private final ReunionService reunionService;
    private final EtapeService etapeService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long enseignantId = SecurityUtils.getCurrentUserId();

        model.addAttribute("stages", stageService.findByEncadrant(enseignantId));
        model.addAttribute("reunions", reunionService.findProchainesParEncadrant(enseignantId));
        model.addAttribute("etapesAValider", etapeService.findAValider(enseignantId));
        return "enseignant/dashboard";
    }
}
