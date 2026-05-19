package model;

public class Product {
    private String name;
    private int price;
    private int stock; // 💡 재고 변수가 추가되었습니다!

    public Product(String name, int price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getStock() { return stock; } // 💡 여기서 재고를 넘겨줍니다!

    // 재고 1개 감소 메서드
    public void decreaseStock() {
        if (this.stock > 0) this.stock--;
    }
}