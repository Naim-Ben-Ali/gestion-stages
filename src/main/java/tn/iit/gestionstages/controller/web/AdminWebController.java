package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.service.StageService;
import tn.iit.gestionstages.service.StatistiquesService;

/** Espace de l'administrateur pédagogique (URLs /admin/**, réservées au rôle ADMIN par SecurityConfig). */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminWebController {

    private final StatistiquesService statistiquesService;
    private final StageService stageService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", statistiquesService.getStatistiques());
        model.addAttribute("stagesSansEncadrant", stageService.findSansEncadrant());
        return "admin/dashboard";
    }
}
