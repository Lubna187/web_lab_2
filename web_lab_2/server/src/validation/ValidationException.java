package validation;

/** Thrown when the client sends wrong data. Becomes HTTP 400. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
