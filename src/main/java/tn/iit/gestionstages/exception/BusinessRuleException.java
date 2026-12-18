package tn.iit.gestionstages.exception;

/** Règle métier violée → à traduire en HTTP 400 (ou 409) par le @ControllerAdvice. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
