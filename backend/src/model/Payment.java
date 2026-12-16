package model;

import interfaces.Payable;

public abstract class Payment implements Payable {

    protected double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public abstract void makePayment();

    public void showAmount() {
        System.out.println("Payment Amount: ₹" + amount);
    }

    @Override
    public void pay() {

        makePayment();
    }
}
