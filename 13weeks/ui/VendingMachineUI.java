package ui;

import service.VendingMachineService;
import model.Product;
import payment.*; // 💡 결제 패키지 전체 임포트
import exception.*; // 💡 예외 패키지 전체 임포트
import java.util.List;
import java.util.Scanner;

public class VendingMachineUI {
    private Scanner scanner;
    private VendingMachineService vmService;

    public VendingMachineUI(VendingMachineService vmService) {
        this.scanner = new Scanner(System.in);
        this.vmService = vmService;
    }

    public void start() {
        System.out.println("=== 자판기 결제 수단 선택 ===");
        System.out.println("1. 현금 결제");
        System.out.println("2. 카드 결제");
        System.out.print("결제 수단을 선택해주세요: ");
        int paymentMethod = scanner.nextInt();

        if (paymentMethod == 1) {
            handleCashPayment();
        } else if (paymentMethod == 2) {
            handleCardPayment();
        }
        scanner.close();
    }

    private void displayMenu() {
        List<Product> products = vmService.getProductList();
        if (products.isEmpty()) {
            System.out.println("[안내] 등록된 상품이 없습니다. products.txt 파일을 확인해주세요.");
            return;
        }
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            String stockStatus = p.getStock() > 0 ? p.getStock() + "개" : "품절";
            System.out.printf("%2d. %-14s (%4d원) [재고: %s]\n", (i + 1), p.getName(), p.getPrice(), stockStatus);
        }
    }

    private void handleCashPayment() {
        while (true) {
            System.out.println("\n----------------------------------");
            System.out.println("[현재 투입된 금액: " + vmService.getCurrentBalance() + "원]");
            System.out.println("1. 동전 넣기  |  2. 지폐 넣기  |  3. 상품 선택하기  |  0. 반환 레버");
            System.out.println("----------------------------------");
            System.out.print("작업 선택: ");
            int actionChoice = scanner.nextInt();

            try {
                if (actionChoice == 1) {
                    System.out.print("투입할 동전 금액: ");
                    vmService.insertCoin(scanner.nextInt());

                } else if (actionChoice == 2) {
                    System.out.print("투입할 지폐 금액: ");
                    vmService.insertBill(scanner.nextInt());

                } else if (actionChoice == 3) {
                    System.out.println("\n========================================================");
                    displayMenu();
                    System.out.println("--------------------------------------------------------");
                    System.out.println("99. 금액 추가 투입  |  0. 반환 레버");
                    System.out.println("========================================================");
                    System.out.print("물품 번호 입력: ");
                    int productChoice = scanner.nextInt();

                    if (productChoice == 0) {
                        System.out.println("\n[반환] 잔돈 " + vmService.returnChange() + "원이 반환됩니다.");
                        return;
                    } else if (productChoice == 99) {
                        continue;
                    }

                    int index = productChoice - 1;
                    Product selected = vmService.getProduct(index);

                    if (selected == null) {
                        System.out.println("[경고] 올바른 상품 번호를 입력해주세요.");
                        continue;
                    }

                    System.out.println("\n선택하신 상품: " + selected.getName() + " (" + selected.getPrice() + "원)");
                    System.out.println("1. 확인 (결정)  |  2. 정정 (취소)");
                    System.out.print("선택: ");
                    if (scanner.nextInt() == 1) {
                        // 💡 현금 결제 부품을 조립해서 서비스에 실행을 맡깁니다.
                        vmService.executePayment(new CashPayment(), index);
                        System.out.println("\n[안내] " + selected.getName() + "이(가) 나왔습니다.");
                    }

                } else if (actionChoice == 0) {
                    System.out.println("\n[반환] 잔돈 " + vmService.returnChange() + "원이 반환됩니다.");
                    break;
                }
            } catch (InvalidMoneyException | InvalidPaymentAmountException | OutOfStockException e) {
                System.out.println("[예외 발생] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[알 수 없는 오류] " + e.getMessage());
            }
        }
    }

    private void handleCardPayment() {
        System.out.println("\n========================================================");
        System.out.println("[CARD PAYMENT MODE]");
        displayMenu();
        System.out.println("========================================================");
        System.out.print("물품 번호 입력: ");
        int index = scanner.nextInt() - 1;
        Product selected = vmService.getProduct(index);

        if (selected == null) {
            System.out.println("[경고] 올바른 상품 번호를 입력해주세요. 시스템을 종료합니다.");
            return;
        }

        System.out.println("\n선택하신 상품: " + selected.getName() + " (" + selected.getPrice() + "원)");
        System.out.println("1. 확인 (결정)  |  2. 정정 (취소)");
        System.out.print("선택: ");
        if (scanner.nextInt() == 1) {
            try {
                System.out.print("[시스템] 통신 중... (1: 성공, 2: 오류) : ");
                int cardStatus = scanner.nextInt();

                // 💡 카드 결제 부품을 조립해서 서비스에 넘깁니다.
                vmService.executePayment(new CardPayment(cardStatus), index);
                System.out.println("\n[안내] 카드 결제가 정상 완료되었습니다.");
                System.out.println("[안내] " + selected.getName() + "이(가) 나왔습니다.");

            } catch (CardPaymentFailedException e) {
                // 💡 카드 결제 실패 시 즉시 계좌이체 부품으로 교체 조립하여 구동!
                System.out.println("\n[카드 오류] " + e.getMessage());
                System.out.println("🚨 QR 송금 / 계좌이체 대체 시스템을 가동합니다.");
                System.out.println("[화면에 송금용 QR 코드가 출력되었습니다. 스캔하여 송금해주세요.]");
                System.out.print("송금하신 금액을 직접 입력해주세요: ");
                int transferAmount = scanner.nextInt();

                try {
                    // 💡 계좌이체 부품 조립 후 서비스에 위임
                    vmService.executePayment(new TransferPayment(transferAmount), index);
                    System.out.println("\n[안내] 송금이 정상 확인되었습니다!");
                    System.out.println("[안내] " + selected.getName() + "이(가) 나왔습니다.");

                } catch (InvalidPaymentAmountException ex) {
                    System.out.println("\n[결제 실패] " + ex.getMessage());
                } catch (OutOfStockException ex) {
                    System.out.println("\n[결제 실패] " + ex.getMessage());
                    System.out.println("[안내] 송금하신 [" + transferAmount + "원]은 전액 환불됩니다.");
                } catch (Exception ex) {
                    System.out.println("\n[알 수 없는 오류] " + ex.getMessage());
                }

            } catch (OutOfStockException e) {
                System.out.println("\n[예외 발생] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[알 수 없는 오류] " + e.getMessage());
            }
        }
    }
}