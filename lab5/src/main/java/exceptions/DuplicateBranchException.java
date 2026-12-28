package exceptions;

public class DuplicateBranchException extends StoreException {
    public DuplicateBranchException(String message) {
        super(message);
    }
}
