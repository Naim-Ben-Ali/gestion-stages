package tn.iit.gestionstages.controller.web;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

/**
 * Gestion des erreurs métier de l'interface SSR (les services lèvent ces exceptions).
 *
 *  - Règle métier violée / doublon : on revient sur la page précédente (en-tête Referer)
 *    avec un message d'erreur "flash" affiché en haut de la page (${erreur}).
 *  - Ressource introuvable : page d'erreur 404.
 *
 * Les erreurs d'accès (403) restent gérées par Spring Security : redirection vers /acces-refuse.
 * Limité au package controller.web : l'API REST n'est pas concernée.
 */
@ControllerAdvice(basePackages = "tn.iit.gestionstages.controller.web")
public class WebExceptionHandler {

    @ExceptionHandler({BusinessRuleException.class, DuplicateResourceException.class})
    public String handleErreurMetier(RuntimeException ex, HttpServletRequest request) {
        // Message "flash" : conservé le temps d'une redirection, puis supprimé.
        RequestContextUtils.getOutputFlashMap(request).put("erreur", ex.getMessage());
        return "redirect:" + pagePrecedente(request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleIntrouvable(ResourceNotFoundException ex, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        ModelAndView mav = new ModelAndView("error/erreur");
        mav.addObject("code", 404);
        mav.addObject("titre", "Page introuvable");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    /** Chemin de la page d'où vient la requête, ou "/" si inconnu (le "/" redirige vers le bon tableau de bord). */
    private String pagePrecedente(HttpServletRequest request) {
        String referer = request.getHeader(HttpHeaders.REFERER);
        if (referer == null || referer.isBlank()) {
            return "/";
        }
        // On ne garde que le chemin (+ query) : aucune redirection possible vers un autre site.
        try {
            URI uri = URI.create(referer);
            String chemin = (uri.getRawPath() == null || uri.getRawPath().isEmpty()) ? "/" : uri.getRawPath();
            return uri.getRawQuery() == null ? chemin : chemin + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return "/";
        }
    }
}
