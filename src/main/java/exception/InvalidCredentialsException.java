package exception;

public class InvalidCredentialsException extends RuntimeException {
    /**
     * Constructs a new exception with the specified detail message.
     * 
     * @param message the error message
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }
}