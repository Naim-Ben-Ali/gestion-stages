package tn.iit.gestionstages.controller.web;

import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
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
import tn.iit.gestionstages.controller.web.form.ObservationForm;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.enums.TypeObservation;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** Espace enseignant : ajouter, modifier et supprimer des observations et recommandations sur un stage. */
@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantObservationWebController {

    private final StageService stageService;
    private final ObservationService observationService;
    private final ReunionService reunionService;

    // ------------------------- Ajout -------------------------

    @GetMapping("/stages/{stageId}/observations/nouvelle")
    public String formulaireNouvelle(@PathVariable Long stageId, Model model) {
        Stage stage = stageService.verifierEncadrant(stageId, SecurityUtils.getCurrentUserId());
        preparer(model, stage, "Nouvelle observation", "/enseignant/stages/" + stageId + "/observations", false);
        model.addAttribute("form", new ObservationForm());
        return "enseignant/observation-form";
    }

    @PostMapping("/stages/{stageId}/observations")
    public String ajouter(@PathVariable Long stageId,
                          @Valid @ModelAttribute("form") ObservationForm form,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        if (result.hasErrors()) {
            preparer(model, stage, "Nouvelle observation", "/enseignant/stages/" + stageId + "/observations", false);
            return "enseignant/observation-form";
        }

        observationService.ajouter(stageId, versEntite(form), enseignantId, form.getReunionId());
        redirect.addFlashAttribute("succes", form.getType() == TypeObservation.RECOMMANDATION
                ? "Recommandation ajoutée." : "Observation ajoutée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    // ------------------------- Modification (réservée à l'auteur) -------------------------

    @GetMapping("/observations/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Observation observation = observationAutorisee(id);

        ObservationForm form = new ObservationForm();
        form.setType(observation.getType());
        form.setContenu(observation.getContenu());

        preparer(model, observation.getStage(), "Modifier l'observation", "/enseignant/observations/" + id + "/modifier", true);
        model.addAttribute("form", form);
        return "enseignant/observation-form";
    }

    @PostMapping("/observations/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") ObservationForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        Observation observation = observationAutorisee(id);
        if (result.hasErrors()) {
            preparer(model, observation.getStage(), "Modifier l'observation", "/enseignant/observations/" + id + "/modifier", true);
            return "enseignant/observation-form";
        }

        observationService.modifier(id, versEntite(form), SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Observation modifiée.");
        return "redirect:/enseignant/stages/" + observation.getStage().getId();
    }

    @PostMapping("/observations/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Long stageId = observationService.findById(id).getStage().getId();
        observationService.supprimer(id, SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Observation supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    // ------------------------- Méthodes internes -------------------------

    /** Charge l'observation et vérifie que l'enseignant connecté en est l'auteur. */
    private Observation observationAutorisee(Long observationId) {
        Observation observation = observationService.findById(observationId);
        if (!Objects.equals(observation.getAuteur().getId(), SecurityUtils.getCurrentUserId())) {
            throw new AccessDeniedException("Seul l'auteur peut modifier cette observation");
        }
        return observation;
    }

    private void preparer(Model model, Stage stage, String titrePage, String action, boolean edition) {
        model.addAttribute("stage", stage);
        model.addAttribute("titrePage", titrePage);
        model.addAttribute("action", action);
        model.addAttribute("edition", edition);
        model.addAttribute("types", TypeObservation.values());
        // Réunions proposées pour rattacher l'observation (uniquement à la création)
        if (!edition) {
            model.addAttribute("reunions", reunionService.findByStage(stage.getId()));
        }
    }

    private Observation versEntite(ObservationForm form) {
        Observation observation = new Observation();
        observation.setType(form.getType());
        observation.setContenu(form.getContenu().trim());
        return observation;
    }
}
