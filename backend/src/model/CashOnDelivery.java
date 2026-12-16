package model;

public class CashOnDelivery extends Payment {

    public CashOnDelivery(double amount) {

        super(amount);
    }

    @Override
    public void makePayment() {

        System.out.println("Payment method: Cash on Delivery");
        System.out.println("Payment will be collected during delivery.");
    }
}
