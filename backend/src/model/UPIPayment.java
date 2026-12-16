package model;

public class UPIPayment extends Payment {

    private String upiId;

    public UPIPayment(double amount, String upiId) {

        super(amount);
        this.upiId = upiId;
    }

    @Override
    public void makePayment() {

        System.out.println("Payment method: UPI");
        System.out.println("UPI ID: " + upiId);
        System.out.println("UPI Payment Successful!");
    }
}
