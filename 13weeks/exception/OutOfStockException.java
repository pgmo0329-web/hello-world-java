package exception;

public class OutOfStockException extends Exception {//품절 예외처리
    public OutOfStockException(String message) {
        super(message); // 에러 메시지만 보관합니다.
    }
}