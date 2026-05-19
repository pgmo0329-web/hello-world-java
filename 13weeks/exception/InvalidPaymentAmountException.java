package exception;

// 금액이 부족할 때, 초과할 때 모두 이 예외 하나로 퉁칩니다!
public class InvalidPaymentAmountException extends Exception {
    public InvalidPaymentAmountException(String message) {
        super(message);
    }
}
