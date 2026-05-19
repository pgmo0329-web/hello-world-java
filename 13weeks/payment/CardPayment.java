package payment;

import model.Product;
import service.VendingMachineService;
import exception.CardPaymentFailedException;
import exception.OutOfStockException;

public class CardPayment implements PaymentStrategy {
    private int cardStatus;

    // 카드는 단말기 상태값(성공/실패)을 받아서 생성됩니다.
    public CardPayment(int cardStatus) {
        this.cardStatus = cardStatus;
    }

    @Override
    public void processPayment(VendingMachineService service, int index) throws Exception {
        Product selected = service.getProduct(index);
        if (selected == null) return;

        if (selected.getStock() <= 0) {
            throw new OutOfStockException("해당 상품은 현재 [품절]입니다. 다른 상품을 골라주세요.");
        }

        if (cardStatus == 2) {
            throw new CardPaymentFailedException("카드 결제 중 통신 오류가 발생했습니다.");
        }

        selected.decreaseStock();
    }
}