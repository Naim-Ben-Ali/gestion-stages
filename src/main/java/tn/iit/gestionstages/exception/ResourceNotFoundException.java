package tn.iit.gestionstages.exception;

/** Ressource introuvable → à traduire en HTTP 404 par le @ControllerAdvice. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String ressource, Object id) {
        super(ressource + " introuvable (id = " + id + ")");
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
