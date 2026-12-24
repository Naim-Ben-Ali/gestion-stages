package tn.iit.gestionstages.controller.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.DuplicateResourceException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

/**
 * Traduit les exceptions en réponses HTTP au format standard "Problem Details" (RFC 9457).
 * Le front affiche "detail" ; en cas d'erreur de validation, "erreurs" donne un message par champ.
 *
 * Limité au package controller.api : l'interface SSR garde son propre WebExceptionHandler.
 */
@RestControllerAdvice(basePackages = "tn.iit.gestionstages.controller.api")
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail introuvable(ResourceNotFoundException ex) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail doublon(DuplicateResourceException ex) {
        return probleme(HttpStatus.CONFLICT, "Doublon", ex.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail regleMetier(BusinessRuleException ex) {
        return probleme(HttpStatus.BAD_REQUEST, "Règle métier non respectée", ex.getMessage());
    }

    /** Lancée par les services (ce n'est pas mon stage) ou par @PreAuthorize (mauvais rôle). */
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accesRefuse(AccessDeniedException ex) {
        return probleme(HttpStatus.FORBIDDEN, "Accès refusé", ex.getMessage());
    }

    /** Un @Valid a échoué : on renvoie le premier message de chaque champ. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> erreurs.putIfAbsent(e.getField(), e.getDefaultMessage()));

        ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, "Données invalides",
                "Certains champs sont invalides");
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    /** JSON mal formé, date ou valeur d'énumération impossible à lire. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpsIllisible(HttpMessageNotReadableException ex) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête illisible", "Le corps de la requête est absent ou mal formé");
    }

    /** Exemple : /api/admin/stages/abc ou ?statut=INCONNU. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametreInvalide(MethodArgumentTypeMismatchException ex) {
        return probleme(HttpStatus.BAD_REQUEST, "Paramètre invalide",
                "Valeur invalide pour le paramètre « " + ex.getName() + " »");
    }

    /** Filet de sécurité : contrainte de la base violée (ex. deux créations simultanées du même email). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail contrainteBase(DataIntegrityViolationException ex) {
        return probleme(HttpStatus.CONFLICT, "Conflit", "Cette opération est en conflit avec des données existantes");
    }

    private ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
