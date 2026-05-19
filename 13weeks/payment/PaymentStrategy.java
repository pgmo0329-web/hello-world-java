package payment;

import service.VendingMachineService;

public interface PaymentStrategy {
    // 모든 결제 수단은 이 메서드를 구현해야 합니다.
    void processPayment(VendingMachineService service, int index) throws Exception;
}