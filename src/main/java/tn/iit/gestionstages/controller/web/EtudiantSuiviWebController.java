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
import tn.iit.gestionstages.controller.web.form.AvancementForm;
import tn.iit.gestionstages.controller.web.form.LivrableForm;
import tn.iit.gestionstages.entity.EtapeStage;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.security.SecurityUtils;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.StageService;

/**
 * Espace étudiant : déclarer l'avancement d'une étape et gérer ses livrables.
 * Les règles métier (stage en cours, propriétaire du stage…) sont vérifiées par les services ;
 * en cas de violation, WebExceptionHandler renvoie l'étudiant sur la page précédente avec un message.
 */
@Controller
@RequestMapping("/etudiant")
@RequiredArgsConstructor
public class EtudiantSuiviWebController {

    private final StageService stageService;
    private final EtapeService etapeService;
    private final LivrableService livrableService;

    // =====================================================================
    //  Avancement d'une étape
    // =====================================================================

    @GetMapping("/etapes/{id}/avancement")
    public String formulaireAvancement(@PathVariable Long id, Model model) {
        EtapeStage etape = etapeAutorisee(id);

        AvancementForm form = new AvancementForm();
        form.setAvancement(etape.getAvancement());
        form.setCommentaire(etape.getCommentaireEtudiant());

        model.addAttribute("etape", etape);
        model.addAttribute("form", form);
        return "etudiant/avancement";
    }

    @PostMapping("/etapes/{id}/avancement")
    public String declarerAvancement(@PathVariable Long id,
                                     @Valid @ModelAttribute("form") AvancementForm form,
                                     BindingResult result,
                                     Model model,
                                     RedirectAttributes redirect) {
        EtapeStage etape = etapeAutorisee(id);
        if (result.hasErrors()) {
            model.addAttribute("etape", etape);
            return "etudiant/avancement";
        }

        etapeService.declarerAvancement(id, SecurityUtils.getCurrentUserId(),
                form.getAvancement(), WebUtils.nullSiVide(form.getCommentaire()));

        redirect.addFlashAttribute("succes", form.getAvancement() == 100
                ? "Étape déclarée terminée : elle est en attente de validation par votre encadrant."
                : "Avancement enregistré.");
        return "redirect:/etudiant/dashboard";
    }

    // =====================================================================
    //  Livrables (liens vers les documents, dépôts, démos…)
    // =====================================================================

    @GetMapping("/livrables/nouveau")
    public String formulaireNouveauLivrable(Model model) {
        Stage stage = stageDeLEtudiant();
        preparerFormulaireLivrable(model, stage, false, "/etudiant/livrables/nouveau");
        model.addAttribute("form", new LivrableForm());
        return "etudiant/livrable-form";
    }

    @PostMapping("/livrables/nouveau")
    public String deposerLivrable(@Valid @ModelAttribute("form") LivrableForm form,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirect) {
        Stage stage = stageDeLEtudiant();
        if (result.hasErrors()) {
            preparerFormulaireLivrable(model, stage, false, "/etudiant/livrables/nouveau");
            return "etudiant/livrable-form";
        }

        livrableService.deposer(stage.getId(), versEntite(form), SecurityUtils.getCurrentUserId(), form.getEtapeId());
        redirect.addFlashAttribute("succes", "Livrable déposé.");
        return "redirect:/etudiant/dashboard";
    }

    @GetMapping("/livrables/{id}/modifier")
    public String formulaireModifierLivrable(@PathVariable Long id, Model model) {
        Livrable livrable = livrableAutorise(id);

        LivrableForm form = new LivrableForm();
        form.setTitre(livrable.getTitre());
        form.setLien(livrable.getLien());
        form.setDescription(livrable.getDescription());

        preparerFormulaireLivrable(model, livrable.getStage(), true, "/etudiant/livrables/" + id + "/modifier");
        model.addAttribute("form", form);
        return "etudiant/livrable-form";
    }

    @PostMapping("/livrables/{id}/modifier")
    public String modifierLivrable(@PathVariable Long id,
                                   @Valid @ModelAttribute("form") LivrableForm form,
                                   BindingResult result,
                                   Model model,
                                   RedirectAttributes redirect) {
        Livrable livrable = livrableAutorise(id);
        if (result.hasErrors()) {
            preparerFormulaireLivrable(model, livrable.getStage(), true, "/etudiant/livrables/" + id + "/modifier");
            return "etudiant/livrable-form";
        }

        livrableService.modifier(id, versEntite(form), SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Livrable modifié.");
        return "redirect:/etudiant/dashboard";
    }

    @PostMapping("/livrables/{id}/supprimer")
    public String supprimerLivrable(@PathVariable Long id, RedirectAttributes redirect) {
        livrableService.supprimer(id, SecurityUtils.getCurrentUserId());
        redirect.addFlashAttribute("succes", "Livrable supprimé.");
        return "redirect:/etudiant/dashboard";
    }

    // =====================================================================
    //  Méthodes internes
    // =====================================================================

    /** Charge l'étape et vérifie qu'elle appartient bien à un stage de l'étudiant connecté. */
    private EtapeStage etapeAutorisee(Long etapeId) {
        EtapeStage etape = etapeService.findById(etapeId);
        stageService.verifierEtudiant(etape.getStage().getId(), SecurityUtils.getCurrentUserId());
        return etape;
    }

    private Livrable livrableAutorise(Long livrableId) {
        Livrable livrable = livrableService.findById(livrableId);
        stageService.verifierEtudiant(livrable.getStage().getId(), SecurityUtils.getCurrentUserId());
        return livrable;
    }

    /** Stage actif de l'étudiant, à défaut son stage le plus récent (même règle que le tableau de bord). */
    private Stage stageDeLEtudiant() {
        Long etudiantId = SecurityUtils.getCurrentUserId();
        return stageService.findStageActif(etudiantId)
                .orElseGet(() -> stageService.findByEtudiant(etudiantId).stream().findFirst()
                        .orElseThrow(() -> new BusinessRuleException("Aucun stage ne vous est affecté")));
    }

    private void preparerFormulaireLivrable(Model model, Stage stage, boolean edition, String action) {
        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapeService.findByStage(stage.getId()));
        model.addAttribute("edition", edition);
        model.addAttribute("action", action);
    }

    private Livrable versEntite(LivrableForm form) {
        Livrable livrable = new Livrable();
        livrable.setTitre(form.getTitre().trim());
        livrable.setLien(form.getLien().trim());
        livrable.setDescription(WebUtils.nullSiVide(form.getDescription()));
        return livrable;
    }
}
