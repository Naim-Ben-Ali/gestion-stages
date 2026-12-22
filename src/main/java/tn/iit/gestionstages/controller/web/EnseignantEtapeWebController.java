package tn.iit.gestionstages.controller.web;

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
import tn.iit.gestionstages.controller.web.form.EtapeForm;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.StageService;

/** Espace enseignant : créer, modifier, supprimer, valider ou rejeter les étapes d'un stage encadré. */
@Controller
@RequestMapping("/enseignant")
@RequiredArgsConstructor
public class EnseignantEtapeWebController {

    private final StageService stageService;
    private final EtapeService etapeService;

    // ------------------------- Création -------------------------

    @GetMapping("/stages/{stageId}/etapes/nouvelle")
    public String formulaireNouvelle(@PathVariable Long stageId, Model model) {
        Stage stage = stageService.verifierEncadrant(stageId, SecurityUtils.getCurrentUserId());

        EtapeForm form = new EtapeForm();
        form.setOrdre(etapeService.findByStage(stageId).size() + 1);   // numéro proposé : à la suite des étapes existantes

        preparer(model, stage, "Nouvelle étape", "/enseignant/stages/" + stageId + "/etapes");
        model.addAttribute("form", form);
        return "enseignant/etape-form";
    }

    @PostMapping("/stages/{stageId}/etapes")
    public String creer(@PathVariable Long stageId,
                        @Valid @ModelAttribute("form") EtapeForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        Stage stage = stageService.verifierEncadrant(stageId, enseignantId);
        if (result.hasErrors()) {
            preparer(model, stage, "Nouvelle étape", "/enseignant/stages/" + stageId + "/etapes");
            return "enseignant/etape-form";
        }

        etapeService.ajouter(stageId, versEntite(form), enseignantId);
        redirect.addFlashAttribute("succes", "Étape ajoutée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    // ------------------------- Modification -------------------------

    @GetMapping("/etapes/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        EtapeStage etape = etapeService.findById(id);
        Stage stage = stageService.verifierEncadrant(etape.getStage().getId(), SecurityUtils.getCurrentUserId());

        EtapeForm form = new EtapeForm();
        form.setTitre(etape.getTitre());
        form.setOrdre(etape.getOrdre());
        form.setDescription(etape.getDescription());
        form.setDateEcheance(etape.getDateEcheance());

        preparer(model, stage, "Modifier l'étape", "/enseignant/etapes/" + id + "/modifier");
        model.addAttribute("form", form);
        return "enseignant/etape-form";
    }

    @PostMapping("/etapes/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") EtapeForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        Long enseignantId = SecurityUtils.getCurrentUserId();
        EtapeStage etape = etapeService.findById(id);
        Stage stage = stageService.verifierEncadrant(etape.getStage().getId(), enseignantId);
        if (result.hasErrors()) {
            preparer(model, stage, "Modifier l'étape", "/enseignant/etapes/" + id + "/modifier");
            return "enseignant/etape-form";
        }

        etapeService.modifier(id, versEntite(form), enseignantId);
        redirect.addFlashAttribute("succes", "Étape modifiée.");
        return "redirect:/enseignant/stages/" + stage.getId();
    }

    // ------------------------- Suppression, validation, rejet -------------------------

    @PostMapping("/etapes/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        Long stageId = etapeService.findById(id).getStage().getId();
        etapeService.supprimer(id, SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Étape supprimée.");
        return "redirect:/enseignant/stages/" + stageId;
    }

    @PostMapping("/etapes/{id}/valider")
    public String valider(@PathVariable Long id,
                          @RequestParam(required = false) String commentaire,
                          RedirectAttributes redirect) {
        EtapeStage etape = etapeService.valider(id, SecurityUtils.getCurrentUserId(), commentaire);
        redirect.addFlashAttribute("succes", "Étape « " + etape.getTitre() + " » validée.");
        return "redirect:/enseignant/stages/" + etape.getStage().getId();
    }

    @PostMapping("/etapes/{id}/rejeter")
    public String rejeter(@PathVariable Long id,
                          @RequestParam(required = false) String motif,
                          RedirectAttributes redirect) {
        EtapeStage etape = etapeService.rejeter(id, SecurityUtils.getCurrentUserId(), motif);
        redirect.addFlashAttribute("succes", "Étape « " + etape.getTitre() + " » rejetée : l'étudiant doit la corriger.");
        return "redirect:/enseignant/stages/" + etape.getStage().getId();
    }

    // ------------------------- Méthodes internes -------------------------

    private void preparer(Model model, Stage stage, String titrePage, String action) {
        model.addAttribute("stage", stage);
        model.addAttribute("titrePage", titrePage);
        model.addAttribute("action", action);
    }

    private EtapeStage versEntite(EtapeForm form) {
        EtapeStage etape = new EtapeStage();
        etape.setTitre(form.getTitre().trim());
        etape.setOrdre(form.getOrdre());
        etape.setDescription(WebUtils.nullSiVide(form.getDescription()));
        etape.setDateEcheance(form.getDateEcheance());
        return etape;
    }
}
