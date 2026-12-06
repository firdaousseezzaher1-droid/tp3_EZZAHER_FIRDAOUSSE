package ma.eniad.app.exception;

public class ContrainteException extends DonneesException {

    public ContrainteException(String message) {
        super(message);
    }

    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}