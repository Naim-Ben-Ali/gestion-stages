package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.iit.gestionstages.controller.web.form.ChangerMotDePasseForm;
import tn.iit.gestionstages.dto.auth.ChangePasswordRequest;
import tn.iit.gestionstages.service.AuthService;

/**
 * Changement de mot de passe, commun aux trois rôles (URL /mot-de-passe : réservée aux utilisateurs connectés
 * par "anyRequest().authenticated()" dans SecurityConfig).
 */
@Controller
@RequestMapping("/mot-de-passe")
@RequiredArgsConstructor
public class CompteWebController {

    private final AuthService authService;

    @GetMapping
    public String formulaire(Model model) {
        model.addAttribute("form", new ChangerMotDePasseForm());
        return "compte/mot-de-passe";
    }

    @PostMapping
    public String changer(@Valid @ModelAttribute("form") ChangerMotDePasseForm form,
                          BindingResult result,
                          RedirectAttributes redirect) {
        if (!result.hasFieldErrors("nouveauMotDePasse") && !result.hasFieldErrors("confirmation")
                && !form.getNouveauMotDePasse().equals(form.getConfirmation())) {
            result.rejectValue("confirmation", "confirmation.differente", "La confirmation ne correspond pas au nouveau mot de passe");
        }
        if (result.hasErrors()) {
            return "compte/mot-de-passe";
        }

        // L'ancien mot de passe est vérifié par le service (BusinessRuleException → message sur cette page).
        authService.changerMotDePasse(new ChangePasswordRequest(form.getAncienMotDePasse(), form.getNouveauMotDePasse()));

        redirect.addFlashAttribute("succes", "Votre mot de passe a été modifié.");
        return "redirect:/";
    }
}
