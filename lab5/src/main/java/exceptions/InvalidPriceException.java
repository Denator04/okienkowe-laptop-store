package exceptions;

public class InvalidPriceException extends StoreException {
    public InvalidPriceException(String message) {
        super(message);
    }
}
