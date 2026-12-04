package miniproject.bank;

/** Custom business exception raised when an account cannot cover an operation. */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
