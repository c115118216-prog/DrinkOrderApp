package mis.javafxbmi;

public class Drink {
    private String name;      // 飲料名稱
    private int price;        // 單價
    private String imagePath; // 圖片檔名

    public Drink(String name, int price, String imagePath) {
        this.name = name;
        this.price = price;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    // 計算小計（單價 + 加料費）* 杯數 - 環保杯折扣
    public int calculateSubtotal(int quantity, int toppingPrice, boolean bringCup) {
        int unitTotal = price + toppingPrice;
        int subtotal = unitTotal * quantity;
        if (bringCup) {
            subtotal -= 5 * quantity; // 自備環保杯每杯折 5 元
        }
        return subtotal;
    }

    @Override
    public String toString() {
        return name + " ($" + price + ")";
    }
}