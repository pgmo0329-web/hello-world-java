package service;

import model.Product;
import payment.PaymentStrategy; // 💡 결제 전략 인터페이스 임포트
import exception.InvalidMoneyException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VendingMachineService {
    private List<Product> productList = new ArrayList<>();
    private int currentBalance = 0;

    public VendingMachineService() {
        loadProductsFromFile("2023041026/13weeks/products.txt");
    }

    private void loadProductsFromFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 3) {
                    String name = data[0].trim();
                    int price = Integer.parseInt(data[1].trim());
                    int stock = Integer.parseInt(data[2].trim());
                    productList.add(new Product(name, price, stock));
                }
            }
            System.out.println("[시스템] " + productList.size() + "개의 상품 데이터를 성공적으로 불러왔습니다.");
        } catch (IOException e) {
            System.out.println("[시스템 에러] " + filename + " 파일을 찾을 수 없습니다.");
        }
    }

    public List<Product> getProductList() { return productList; }
    public int getCurrentBalance() { return currentBalance; }

    public Product getProduct(int index) {
        if (index < 0 || index >= productList.size()) return null;
        return productList.get(index);
    }

    public void insertCoin(int coin) throws InvalidMoneyException {
        if (coin != 100 && coin != 500) {
            throw new InvalidMoneyException(coin + "원 동전은 인식할 수 없습니다. (반환구로 뱉어냄)");
        }
        currentBalance += coin;
    }

    public void insertBill(int bill) throws InvalidMoneyException {
        if (bill != 1000) {
            throw new InvalidMoneyException(bill + "원권은 사용할 수 없습니다. 1000원권만 투입해주세요. (뱉어냄)");
        }
        currentBalance += bill;
    }

    public int returnChange() {
        int change = currentBalance;
        currentBalance = 0;
        return change;
    }

    // 💡 현금 결제 부품이 내부 잔액을 차감할 수 있도록 열어둔 메서드
    public void deductCashBalance(int amount) {
        this.currentBalance -= amount;
    }

    // 💡 핵심: 어떤 결제 수단(Strategy)이 들어오든 범용적으로 실행해주는 포털 메서드!
    public void executePayment(PaymentStrategy strategy, int index) throws Exception {
        strategy.processPayment(this, index);
    }
}