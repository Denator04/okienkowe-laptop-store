package exceptions;

public class BranchNotFoundException extends StoreException {
    public BranchNotFoundException(String message) {
        super(message);
    }
}
