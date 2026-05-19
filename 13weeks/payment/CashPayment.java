package payment;

import model.Product;
import service.VendingMachineService;
import exception.InvalidPaymentAmountException;
import exception.OutOfStockException;

public class CashPayment implements PaymentStrategy {
    @Override
    public void processPayment(VendingMachineService service, int index) throws Exception {
        Product selected = service.getProduct(index);
        if (selected == null) return;

        if (selected.getStock() <= 0) {
            throw new OutOfStockException("해당 상품은 현재 [품절]입니다. 다른 상품을 골라주세요.");
        }

        int currentBalance = service.getCurrentBalance();
        if (currentBalance < selected.getPrice()) {
            throw new InvalidPaymentAmountException("잔액이 " + (selected.getPrice() - currentBalance) + "원 부족합니다.");
        }

        // 검증 완료 시 돈 차감 및 재고 감소
        service.deductCashBalance(selected.getPrice());
        selected.decreaseStock();
    }
}