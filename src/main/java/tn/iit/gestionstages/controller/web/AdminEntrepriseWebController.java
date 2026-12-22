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
import tn.iit.gestionstages.controller.web.form.EntrepriseForm;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.service.EntrepriseService;

/** Espace administrateur : gestion des entreprises d'accueil (liste avec recherche, création, modification, suppression). */
@Controller
@RequestMapping("/admin/entreprises")
@RequiredArgsConstructor
public class AdminEntrepriseWebController {

    private final EntrepriseService entrepriseService;

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("entreprises", entrepriseService.rechercher(q));
        model.addAttribute("q", q);
        return "admin/entreprises";
    }

    // ------------------------- Création -------------------------

    @GetMapping("/nouvelle")
    public String formulaireNouvelle(Model model) {
        preparer(model, false, "/admin/entreprises/nouvelle");
        model.addAttribute("form", new EntrepriseForm());
        return "admin/entreprise-form";
    }

    @PostMapping("/nouvelle")
    public String creer(@Valid @ModelAttribute("form") EntrepriseForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparer(model, false, "/admin/entreprises/nouvelle");
            return "admin/entreprise-form";
        }

        Entreprise entreprise = entrepriseService.creer(versEntite(form));
        redirect.addFlashAttribute("succes", "Entreprise « " + entreprise.getNom() + " » créée.");
        return "redirect:/admin/entreprises";
    }

    // ------------------------- Modification -------------------------

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Entreprise entreprise = entrepriseService.findById(id);

        EntrepriseForm form = new EntrepriseForm();
        form.setNom(entreprise.getNom());
        form.setSecteur(entreprise.getSecteur());
        form.setAdresse(entreprise.getAdresse());
        form.setEmailContact(entreprise.getEmailContact());
        form.setTelephone(entreprise.getTelephone());
        form.setTuteurEntreprise(entreprise.getTuteurEntreprise());

        preparer(model, true, "/admin/entreprises/" + id + "/modifier");
        model.addAttribute("form", form);
        return "admin/entreprise-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") EntrepriseForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparer(model, true, "/admin/entreprises/" + id + "/modifier");
            return "admin/entreprise-form";
        }

        entrepriseService.modifier(id, versEntite(form));
        redirect.addFlashAttribute("succes", "Entreprise modifiée.");
        return "redirect:/admin/entreprises";
    }

    // ------------------------- Suppression -------------------------

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        entrepriseService.supprimer(id);
        redirect.addFlashAttribute("succes", "Entreprise supprimée.");
        return "redirect:/admin/entreprises";
    }

    // ------------------------- Méthodes internes -------------------------

    private void preparer(Model model, boolean edition, String action) {
        model.addAttribute("edition", edition);
        model.addAttribute("action", action);
    }

    private Entreprise versEntite(EntrepriseForm form) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(form.getNom().trim());
        entreprise.setSecteur(WebUtils.nullSiVide(form.getSecteur()));
        entreprise.setAdresse(WebUtils.nullSiVide(form.getAdresse()));
        entreprise.setEmailContact(WebUtils.nullSiVide(form.getEmailContact()));
        entreprise.setTelephone(WebUtils.nullSiVide(form.getTelephone()));
        entreprise.setTuteurEntreprise(WebUtils.nullSiVide(form.getTuteurEntreprise()));
        return entreprise;
    }
}
