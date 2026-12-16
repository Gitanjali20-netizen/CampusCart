package model;

public class OrderItem {

    private Product product;
    private int quantity;
    private double price;

    public OrderItem(Product product, int quantity) {

        this.product = product;
        this.quantity = quantity;
        this.price = product.getPrice();
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotalPrice() {

        return price * quantity;
    }

    public void displayOrderItem() {

        System.out.println("Product: "
                + product.getProductName());

        System.out.println("Price: ₹"
                + price);

        System.out.println("Quantity: "
                + quantity);

        System.out.println("Total: ₹"
                + getTotalPrice());
    }
}
