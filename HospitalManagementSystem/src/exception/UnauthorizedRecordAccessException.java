package exception;
public class UnauthorizedRecordAccessException extends Exception {
    public UnauthorizedRecordAccessException(String message) {
        super(message);
    }
}