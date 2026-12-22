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
import tn.iit.gestionstages.controller.web.form.EtudiantForm;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.service.EtudiantService;

/** Espace administrateur : gestion des étudiants (liste avec recherche, création, modification, activation, suppression). */
@Controller
@RequestMapping("/admin/etudiants")
@RequiredArgsConstructor
public class AdminEtudiantWebController {

    private final EtudiantService etudiantService;

    @GetMapping
    public String liste(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("etudiants", etudiantService.rechercher(q));
        model.addAttribute("q", q);
        return "admin/etudiants";
    }

    // ------------------------- Création -------------------------

    @GetMapping("/nouveau")
    public String formulaireNouveau(Model model) {
        preparer(model, false, "/admin/etudiants/nouveau");
        model.addAttribute("form", new EtudiantForm());
        return "admin/etudiant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EtudiantForm form,
                        BindingResult result,
                        Model model,
                        RedirectAttributes redirect) {
        WebUtils.verifierMotDePasseInitial(result, form.getMotDePasse());
        if (result.hasErrors()) {
            preparer(model, false, "/admin/etudiants/nouveau");
            return "admin/etudiant-form";
        }

        Etudiant etudiant = etudiantService.creer(versEntite(form), form.getMotDePasse());
        redirect.addFlashAttribute("succes", "Étudiant « " + etudiant.getNomComplet() + " » créé.");
        return "redirect:/admin/etudiants";
    }

    // ------------------------- Modification -------------------------

    @GetMapping("/{id}/modifier")
    public String formulaireModifier(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantService.findById(id);

        EtudiantForm form = new EtudiantForm();
        form.setNom(etudiant.getNom());
        form.setPrenom(etudiant.getPrenom());
        form.setEmail(etudiant.getEmail());
        form.setTelephone(etudiant.getTelephone());
        form.setMatricule(etudiant.getMatricule());
        form.setFiliere(etudiant.getFiliere());
        form.setNiveau(etudiant.getNiveau());

        preparer(model, true, "/admin/etudiants/" + id + "/modifier");
        model.addAttribute("form", form);
        return "admin/etudiant-form";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id,
                           @Valid @ModelAttribute("form") EtudiantForm form,
                           BindingResult result,
                           Model model,
                           RedirectAttributes redirect) {
        if (result.hasErrors()) {
            preparer(model, true, "/admin/etudiants/" + id + "/modifier");
            return "admin/etudiant-form";
        }

        etudiantService.modifier(id, versEntite(form));
        redirect.addFlashAttribute("succes", "Étudiant modifié.");
        return "redirect:/admin/etudiants";
    }

    // ------------------------- Compte : activation, suppression -------------------------

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam boolean actif, RedirectAttributes redirect) {
        etudiantService.changerStatutCompte(id, actif);
        redirect.addFlashAttribute("succes", actif ? "Compte activé." : "Compte désactivé.");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        etudiantService.supprimer(id);
        redirect.addFlashAttribute("succes", "Étudiant supprimé.");
        return "redirect:/admin/etudiants";
    }

    // ------------------------- Méthodes internes -------------------------

    private void preparer(Model model, boolean edition, String action) {
        model.addAttribute("edition", edition);
        model.addAttribute("action", action);
    }

    private Etudiant versEntite(EtudiantForm form) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(form.getNom().trim());
        etudiant.setPrenom(form.getPrenom().trim());
        etudiant.setEmail(form.getEmail().trim());
        etudiant.setTelephone(WebUtils.nullSiVide(form.getTelephone()));
        etudiant.setMatricule(form.getMatricule().trim());
        etudiant.setFiliere(WebUtils.nullSiVide(form.getFiliere()));
        etudiant.setNiveau(WebUtils.nullSiVide(form.getNiveau()));
        return etudiant;
    }
}
