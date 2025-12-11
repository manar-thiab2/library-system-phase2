package exception;

public class BorrowNotAllowedException extends RuntimeException {
  
    public BorrowNotAllowedException(String message) {
        super(message);
    }
}