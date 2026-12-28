package exceptions;

public class DatabaseException extends StoreException {
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
