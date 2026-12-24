package tn.iit.gestionstages.controller.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.dto.statistiques.StatistiquesStages;
import tn.iit.gestionstages.service.StatistiquesService;

/** API administrateur : chiffres du tableau de bord. */
@RestController
@RequestMapping("/api/admin/statistiques")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminStatistiquesApiController {

    private final StatistiquesService statistiquesService;

    @GetMapping
    public StatistiquesStages consulter() {
        return statistiquesService.getStatistiques();
    }
}
