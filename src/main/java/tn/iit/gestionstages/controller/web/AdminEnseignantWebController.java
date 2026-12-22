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
import tn.iit.gestionstages.controller.web.form.EnseignantForm;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.service.EnseignantService;

/** Espace administrateur : gestion des enseignants (liste avec recherche, création, modification, activation, suppression). */
@Controller
@RequestMapping("/admin/enseignants")
@RequiredArgsConstructor
public class AdminEnseignantWebController {

    private final EnseignantService enseignantService;

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("enseignants", enseignantService.rechercher(q));
        model.addAttribute("q", q);
        return "admin/enseignants";
    }

    // ------------------------- Création -------------------------

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        preparer(model, false, "/admin/enseignants/nouveau");
        model.addAttribute("form", new EnseignantForm());
        return "admin/enseignant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EnseignantForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        WebUtils.verifierMotDePasseInitial(result, form.getMotDePasse());
        if (result.hasErrors()) {
            preparer(model, false, "/admin/enseignants/nouveau");
            return "admin/enseignant-form";
        }

        Enseignant enseignant = enseignantService.creer(versEntite(form), form.getMotDePasse());
        redirect.addFlashAttribute("succes", "Enseignant « " + enseignant.getNomComplet() + " » créé.");
        return "redirect:/admin/enseignants";
    }

    // ------------------------- Modification -------------------------

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Enseignant enseignant = enseignantService.findById(id);

        EnseignantForm form = new EnseignantForm();
        form.setNom(enseignant.getNom());
        form.setPrenom(enseignant.getPrenom());
        form.setEmail(enseignant.getEmail());
        form.setTelephone(enseignant.getTelephone());
        form.setGrade(enseignant.getGrade());
        form.setDepartement(enseignant.getDepartement());

        preparer(model, true, "/admin/enseignants/" + id + "/modifier");
        model.addAttribute("form", form);
        return "admin/enseignant-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") EnseignantForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparer(model, true, "/admin/enseignants/" + id + "/modifier");
            return "admin/enseignant-form";
        }

        enseignantService.modifier(id, versEntite(form));
        redirect.addFlashAttribute("succes", "Enseignant modifié.");
        return "redirect:/admin/enseignants";
    }

    // ------------------------- Compte : activation, suppression -------------------------

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam boolean actif, RedirectAttributes redirect) {
        enseignantService.changerStatutCompte(id, actif);
        redirect.addFlashAttribute("succes", actif ? "Compte activé." : "Compte désactivé.");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        enseignantService.supprimer(id);
        redirect.addFlashAttribute("succes", "Enseignant supprimé.");
        return "redirect:/admin/enseignants";
    }

    // ------------------------- Méthodes internes -------------------------

    private void preparer(Model model, boolean edition, String action) {
        model.addAttribute("edition", edition);
        model.addAttribute("action", action);
    }

    private Enseignant versEntite(EnseignantForm form) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(form.getNom().trim());
        enseignant.setPrenom(form.getPrenom().trim());
        enseignant.setEmail(form.getEmail().trim());
        enseignant.setTelephone(WebUtils.nullSiVide(form.getTelephone()));
        enseignant.setGrade(WebUtils.nullSiVide(form.getGrade()));
        enseignant.setDepartement(WebUtils.nullSiVide(form.getDepartement()));
        return enseignant;
    }
}
