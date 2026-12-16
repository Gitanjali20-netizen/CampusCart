package model;

public class Book extends Product {

    private String author;
    private String subject;

    public Book(int productId, String productName,
                double price, String condition,
                String sellerName, String author,
                String subject) {

        super(productId, productName, price,
              "Books", condition, sellerName);

        this.author = author;
        this.subject = subject;
    }

    public String getAuthor() {
        return author;
    }

    public String getSubject() {
        return subject;
    }

    @Override
    public void displayProduct() {

        System.out.println("===== BOOK DETAILS =====");
        System.out.println("Product Name: " + getProductName());
        System.out.println("Price: ₹" + getPrice());
        System.out.println("Category: " + getCategory());
        System.out.println("Condition: " + getCondition());
        System.out.println("Seller: " + getSellerName());
        System.out.println("Author: " + author);
        System.out.println("Subject: " + subject);
    }
}
