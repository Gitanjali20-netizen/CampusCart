package model;

public class Electronics extends Product {

    private String brand;
    private String warranty;

    public Electronics(int productId, String productName,
                       double price, String condition,
                       String sellerName, String brand,
                       String warranty) {

        super(productId, productName, price,
              "Electronics", condition, sellerName);

        this.brand = brand;
        this.warranty = warranty;
    }

    public String getBrand() {
        return brand;
    }

    public String getWarranty() {
        return warranty;
    }

    @Override
    public void displayProduct() {

        System.out.println("===== ELECTRONICS DETAILS =====");
        System.out.println("Product Name: " + getProductName());
        System.out.println("Price: ₹" + getPrice());
        System.out.println("Category: " + getCategory());
        System.out.println("Condition: " + getCondition());
        System.out.println("Seller: " + getSellerName());
        System.out.println("Brand: " + brand);
        System.out.println("Warranty: " + warranty);
    }
}
