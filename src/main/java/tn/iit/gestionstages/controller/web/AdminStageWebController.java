package tn.iit.gestionstages.controller.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.controller.web.form.NouveauStageForm;
import tn.iit.gestionstages.controller.web.form.StageForm;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.StatutStage;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Espace administrateur : consultation des stages, création, modification, affectation d'un encadrant,
 * changement de statut (AFFECTE → EN_COURS → TERMINE → VALIDE) et suppression.
 */
@Controller
@RequestMapping("/admin/stages")
@RequiredArgsConstructor
public class AdminStageWebController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final EtapeService etapeService;
    private final ReunionService reunionService;
    private final ObservationService observationService;
    private final LivrableService livrableService;

    // =====================================================================
    //  Consultation
    // =====================================================================

    @GetMapping
    public String liste(@RequestParam(required = false) StatutStage statut,
                        @RequestParam(defaultValue = "false") boolean sansEncadrant,
                        Model model) {
        List<Stage> stages;
        if (sansEncadrant) {
            stages = stageService.findSansEncadrant();
        } else if (statut != null) {
            stages = stageService.findByStatut(statut);
        } else {
            stages = stageService.findAll();
        }

        model.addAttribute("stages", stages);
        model.addAttribute("statut", statut);
        model.addAttribute("sansEncadrant", sansEncadrant);
        model.addAttribute("statuts", StatutStage.values());
        return "admin/stages";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Stage stage = stageService.findById(id);

        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapeService.findByStage(id));
        model.addAttribute("reunions", reunionService.findByStage(id));
        model.addAttribute("observations", observationService.findByStage(id));
        model.addAttribute("livrables", livrableService.findByStage(id));
        model.addAttribute("enseignants", enseignantService.findActifs());
        model.addAttribute("statutSuivant", statutSuivant(stage.getStatut()));
        return "admin/stage";
    }

    // =====================================================================
    //  Création
    // =====================================================================

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        preparerCreation(model);
        model.addAttribute("form", new NouveauStageForm());
        return "admin/stage-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") NouveauStageForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparerCreation(model);
            return "admin/stage-form";
        }

        Stage stage = stageService.creer(versEntite(form), form.getEtudiantId(), form.getEntrepriseId());

        // Affectation immédiate de l'encadrant (facultative) : le stage passe alors "en cours".
        if (form.getEncadrantId() != null) {
            stageService.affecterEncadrant(stage.getId(), form.getEncadrantId());
        }

        redirect.addFlashAttribute("succes", "Stage créé.");
        return "redirect:/admin/stages/" + stage.getId();
    }

    // =====================================================================
    //  Modification
    // =====================================================================

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Stage stage = stageService.findById(id);

        StageForm form = new StageForm();
        form.setSujet(stage.getSujet());
        form.setDescription(stage.getDescription());
        form.setDateDebut(stage.getDateDebut());
        form.setDateFin(stage.getDateFin());
        form.setEntrepriseId(stage.getEntreprise().getId());

        preparerModification(model, stage);
        model.addAttribute("form", form);
        return "admin/stage-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") StageForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparerModification(model, stageService.findById(id));
            return "admin/stage-form";
        }

        stageService.modifier(id, versEntite(form), form.getEntrepriseId());
        redirect.addFlashAttribute("succes", "Stage modifié.");
        return "redirect:/admin/stages/" + id;
    }

    // =====================================================================
    //  Actions : encadrant, statut, suppression
    // =====================================================================

    @PostMapping("/{id}/encadrant")
    public String affecterEncadrant(@PathVariable Long id,
                                    @RequestParam Long enseignantId,
                                    RedirectAttributes redirect) {
        stageService.affecterEncadrant(id, enseignantId);
        redirect.addFlashAttribute("succes", "Encadrant affecté.");
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id,
                                @RequestParam StatutStage statut,
                                RedirectAttributes redirect) {
        stageService.changerStatut(id, statut);
        redirect.addFlashAttribute("succes", "Le stage est maintenant « " + statut.name().replace('_', ' ') + " ».");
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        stageService.supprimer(id);
        redirect.addFlashAttribute("succes", "Stage supprimé.");
        return "redirect:/admin/stages";
    }

    // =====================================================================
    //  Méthodes internes
    // =====================================================================

    /** Étudiants sans stage actif, entreprises et enseignants actifs : les listes déroulantes du formulaire. */
    private void preparerCreation(Model model) {
        model.addAttribute("edition", false);
        model.addAttribute("action", "/admin/stages/nouveau");
        model.addAttribute("etudiants", etudiantService.findSansStageActif());
        model.addAttribute("enseignants", enseignantService.findActifs());
        model.addAttribute("entreprises", entrepriseService.findAll());
    }

    private void preparerModification(Model model, Stage stage) {
        model.addAttribute("edition", true);
        model.addAttribute("action", "/admin/stages/" + stage.getId() + "/modifier");
        model.addAttribute("stage", stage);
        model.addAttribute("entreprises", entrepriseService.findAll());
    }

    /** Prochain statut autorisé : le service n'accepte que d'avancer d'un cran à la fois. */
    private StatutStage statutSuivant(StatutStage actuel) {
        return switch (actuel) {
            case AFFECTE -> StatutStage.EN_COURS;
            case EN_COURS -> StatutStage.TERMINE;
            case TERMINE -> StatutStage.VALIDE;
            case VALIDE -> null;
        };
    }

    private Stage versEntite(StageForm form) {
        Stage stage = new Stage();
        stage.setSujet(form.getSujet().trim());
        stage.setDescription(WebUtils.nullSiVide(form.getDescription()));
        stage.setDateDebut(form.getDateDebut());
        stage.setDateFin(form.getDateFin());
        return stage;
    }
}
