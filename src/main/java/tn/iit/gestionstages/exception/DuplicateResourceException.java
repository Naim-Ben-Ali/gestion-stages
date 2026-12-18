package tn.iit.gestionstages.exception;

/** Doublon (email, matricule…) → à traduire en HTTP 409 par le @ControllerAdvice. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
