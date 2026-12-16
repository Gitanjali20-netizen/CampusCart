package model;

import java.util.ArrayList;

public class Order {

    private int orderId;
    private User buyer;
    private ArrayList<OrderItem> orderItems;
    private double totalAmount;
    private String status;

    private String deliveryAddress;
    private String phone;
    private String paymentMethod;
    private String estimatedDelivery;

    public Order(int orderId, User buyer) {

        this.orderId = orderId;
        this.buyer = buyer;
        this.orderItems = new ArrayList<>();
        this.totalAmount = 0;
        this.status = "Placed";

        this.paymentMethod = "COD";
        this.estimatedDelivery = "1-3 days";
    }

    public void addOrderItem(Product product, int quantity) {

        OrderItem item = new OrderItem(product, quantity);

        orderItems.add(item);

        totalAmount += item.getTotalPrice();
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public User getBuyer() {
        return buyer;
    }

    public ArrayList<OrderItem> getOrderItems() {
        return orderItems;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getEstimatedDelivery() {
        return estimatedDelivery;
    }

    public void setEstimatedDelivery(String estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }

    public void displayOrder() {

        System.out.println("===== ORDER DETAILS =====");

        System.out.println("Order ID: " + orderId);

        System.out.println("Buyer: " + buyer.getName());

        System.out.println("Phone: " + phone);

        System.out.println("Delivery Address: " + deliveryAddress);

        System.out.println("Payment: " + paymentMethod);

        System.out.println("Status: " + status);

        System.out.println("Estimated Delivery: "
                + estimatedDelivery);

        System.out.println("-------------------------");

        for (OrderItem item : orderItems) {

            item.displayOrderItem();

            System.out.println("-------------------------");
        }

        System.out.println("Total Amount: ₹"
                + totalAmount);
    }
}