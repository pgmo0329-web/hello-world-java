package exception;

public class CardPaymentFailedException extends Exception {//카드결제 오류 예외
    public CardPaymentFailedException(String message) {
        super(message);
    }
}