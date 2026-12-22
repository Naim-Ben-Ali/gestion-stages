package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.controller.web.form.CompteRenduForm;
import tn.iit.gestionstages.controller.web.form.ReunionForm;
import tn.iit.gestionstages.entity.ReunionSuivi;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.ModeReunion;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** Espace enseignant : planifier, modifier, supprimer une réunion de suivi et saisir son compte rendu. */
@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantReunionWebController {

    private final StageService stageService;
    private final ReunionService reunionService;

    // ------------------------- Planification -------------------------

    @GetMapping("/stages/{stageId}/reunions/nouvelle")
    public String formulaireNouvelle(@PathVariable Long stageId, Model model) {
        Stage stage = stageService.verifierEncadrant(stageId, SecurityUtils.getCurrentUserId());

        ReunionForm form = new ReunionForm();
        form.setMode(ModeReunion.PRESENTIEL);

        preparer(model, stage, "Planifier une réunion", "/enseignant/stages/" + stageId + "/reunions");
        model.addAttribute("form", form);
        return "enseignant/reunion-form";
    }

    @PostMapping("/stages/{stageId}/reunions")
    public String planifier(@PathVariable Long stageId,
                            @Valid @ModelAttribute("form") ReunionForm form,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        if (result.hasErrors()) {
            preparer(model, stage, "Planifier une réunion", "/enseignant/stages/" + stageId + "/reunions");
            return "enseignant/reunion-form";
        }

        reunionService.planifier(stageId, versEntite(form), enseignantId);
        redirect.addFlashAttribute("succes", "Réunion planifiée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    // ------------------------- Modification -------------------------

    @GetMapping("/reunions/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        ReunionSuivi reunion = reunionService.findById(id);
        Stage stage = stageService.verifierEncadrant(reunion.getStage().getId(), SecurityUtils.getCurrentUserId());

        ReunionForm form = new ReunionForm();
        // Le champ HTML "datetime-local" n'affiche que jusqu'aux minutes.
        form.setDateReunion(reunion.getDateReunion().withSecond(0).withNano(0));
        form.setMode(reunion.getMode());
        form.setLieu(reunion.getLieu());
        form.setOrdreDuJour(reunion.getOrdreDuJour());

        preparer(model, stage, "Modifier la réunion", "/enseignant/reunions/" + id + "/modifier");
        model.addAttribute("form", form);
        return "enseignant/reunion-form";
    }

    @PostMapping("/reunions/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") ReunionForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        ReunionSuivi reunion = reunionService.findById(id);
        Stage stage = stageService.verifierEncadrant(reunion.getStage().getId(), enseignantId);
        if (result.hasErrors()) {
            preparer(model, stage, "Modifier la réunion", "/enseignant/reunions/" + id + "/modifier");
            return "enseignant/reunion-form";
        }

        reunionService.modifier(id, versEntite(form), enseignantId);
        redirect.addFlashAttribute("succes", "Réunion modifiée.");
        return "redirect:/enseignant/stages/" + stage.getId();
    }

    // ------------------------- Compte rendu -------------------------

    @GetMapping("/reunions/{id}/compte-rendu")
    public String formulaireCompteRendu(@PathVariable Long id, Model model) {
        ReunionSuivi reunion = reunionService.findById(id);
        stageService.verifierEncadrant(reunion.getStage().getId(), SecurityUtils.getCurrentUserId());

        CompteRenduForm form = new CompteRenduForm();
        form.setCompteRendu(reunion.getCompteRendu());

        model.addAttribute("reunion", reunion);
        model.addAttribute("form", form);
        return "enseignant/compte-rendu-form";
    }

    @PostMapping("/reunions/{id}/compte-rendu")
    public String enregistrerCompteRendu(@PathVariable Long id,
                                         @Valid @ModelAttribute("form") CompteRenduForm form,
                                         BindingResult result,
                                         Model model,
                                         RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        ReunionSuivi reunion = reunionService.findById(id);
        stageService.verifierEncadrant(reunion.getStage().getId(), enseignantId);
        if (result.hasErrors()) {
            model.addAttribute("reunion", reunion);
            return "enseignant/compte-rendu-form";
        }

        reunionService.ajouterCompteRendu(id, form.getCompteRendu(), enseignantId);
        redirect.addFlashAttribute("succes", "Compte rendu enregistré.");
        return "redirect:/enseignant/stages/" + reunion.getStage().getId();
    }

    // ------------------------- Suppression -------------------------

    @PostMapping("/reunions/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Long stageId = reunionService.findById(id).getStage().getId();
        reunionService.supprimer(id, SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Réunion supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    // ------------------------- Méthodes internes -------------------------

    private void preparer(Model model, Stage stage, String titrePage, String action) {
        model.addAttribute("stage", stage);
        model.addAttribute("titrePage", titrePage);
        model.addAttribute("action", action);
        model.addAttribute("modes", ModeReunion.values());
    }

    private ReunionSuivi versEntite(ReunionForm form) {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateReunion(form.getDateReunion());
        reunion.setMode(form.getMode());
        reunion.setLieu(WebUtils.nullSiVide(form.getLieu()));
        reunion.setOrdreDuJour(WebUtils.nullSiVide(form.getOrdreDuJour()));
        return reunion;
    }
}
