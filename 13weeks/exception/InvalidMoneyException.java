package exception;

public class InvalidMoneyException extends Exception {//잘못된 규격의 돈 투입 예외)
    public InvalidMoneyException(String message) {
        super(message);
    }
}