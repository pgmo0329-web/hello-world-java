package payment;

import model.Product;
import service.VendingMachineService;
import exception.InvalidPaymentAmountException;
import exception.OutOfStockException;

public class TransferPayment implements PaymentStrategy {
    private int transferAmount;

    // 계좌이체는 사용자가 송금한 금액을 받아서 생성됩니다.
    public TransferPayment(int transferAmount) {
        this.transferAmount = transferAmount;
    }

    @Override
    public void processPayment(VendingMachineService service, int index) throws Exception {
        Product selected = service.getProduct(index);
        if (selected == null) return;

        if (selected.getStock() <= 0) {
            throw new OutOfStockException("해당 상품은 현재 [품절]입니다.");
        }

        if (transferAmount < selected.getPrice()) {
            throw new InvalidPaymentAmountException("송금하신 금액(" + transferAmount + "원)이 부족합니다. 전액 환불 처리됩니다.");
        }

        if (transferAmount > selected.getPrice()) {
            int overAmount = transferAmount - selected.getPrice();
            throw new InvalidPaymentAmountException("정확한 금액보다 [" + overAmount + "원] 초과 송금되었습니다. 전액(" + transferAmount + "원) 환불 처리합니다.");
        }

        selected.decreaseStock();
    }
}