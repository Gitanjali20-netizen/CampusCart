package model;

public class Stationery extends Product {

    private String type;
    private int quantity;

    public Stationery(int productId, String productName,
                      double price, String condition,
                      String sellerName, String type,
                      int quantity) {

        super(productId, productName, price,
              "Stationery", condition, sellerName);

        this.type = type;
        this.quantity = quantity;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public void displayProduct() {

        System.out.println("===== STATIONERY DETAILS =====");
        System.out.println("Product Name: " + getProductName());
        System.out.println("Price: ₹" + getPrice());
        System.out.println("Category: " + getCategory());
        System.out.println("Condition: " + getCondition());
        System.out.println("Seller: " + getSellerName());
        System.out.println("Type: " + type);
        System.out.println("Quantity: " + quantity);
    }
}
