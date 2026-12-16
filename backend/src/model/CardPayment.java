package model;

public class CardPayment extends Payment {

    private String cardNumber;

    public CardPayment(double amount, String cardNumber) {

        super(amount);
        this.cardNumber = cardNumber;
    }

    @Override
    public void makePayment() {

        System.out.println("Payment method: Card");
        System.out.println("Card ending with: "
                + cardNumber.substring(cardNumber.length() - 4));

        System.out.println("Card Payment Successful!");
    }
}