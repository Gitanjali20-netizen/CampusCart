package model;

import interfaces.Searchable;

public class Product implements Searchable {

    private int productId;
    private String productName;
    private double price;
    private String category;
    private String condition;
    private String sellerName;
    private String status;
    private int sellerId;

    // New fields for product image and details
    private String imageUrl;
    private String description;

    // Default constructor
    public Product() {
        this.status = "AVAILABLE";
        this.imageUrl = "";
        this.description = "";
    }

    // Basic constructor
    public Product(
            int productId,
            String productName,
            double price,
            String category,
            String condition,
            String sellerName
    ) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.condition = condition;
        this.sellerName = sellerName;
        this.status = "AVAILABLE";
        this.sellerId = 0;
        this.imageUrl = "";
        this.description = "";
    }

    // Constructor with status
    public Product(
            int productId,
            String productName,
            double price,
            String category,
            String condition,
            String sellerName,
            String status
    ) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.condition = condition;
        this.sellerName = sellerName;
        this.status = status;
        this.sellerId = 0;
        this.imageUrl = "";
        this.description = "";
    }

    // IMPORTANT: Existing ProductDAO compatibility constructor
    public Product(
            int productId,
            String productName,
            double price,
            String category,
            String condition,
            String sellerName,
            String status,
            int sellerId
    ) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.condition = condition;
        this.sellerName = sellerName;
        this.status = status;
        this.sellerId = sellerId;
        this.imageUrl = "";
        this.description = "";
    }

    // Full constructor with image and description
    public Product(
            int productId,
            String productName,
            double price,
            String category,
            String condition,
            String sellerName,
            String status,
            int sellerId,
            String imageUrl,
            String description
    ) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.condition = condition;
        this.sellerName = sellerName;
        this.status = status;
        this.sellerId = sellerId;
        this.imageUrl = imageUrl;
        this.description = description;
    }

    // Getters
    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getCondition() {
        return condition;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getStatus() {
        return status;
    }

    public int getSellerId() {
        return sellerId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getDescription() {
        return description;
    }

    // Setters
    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Display product details
    public void displayProduct() {
        System.out.println("===== PRODUCT DETAILS =====");
        System.out.println("Product ID: " + productId);
        System.out.println("Product Name: " + productName);
        System.out.println("Price: ₹" + price);
        System.out.println("Category: " + category);
        System.out.println("Condition: " + condition);
        System.out.println("Seller: " + sellerName);
        System.out.println("Seller ID: " + sellerId);
        System.out.println("Status: " + status);
        System.out.println("Image URL: " + imageUrl);
        System.out.println("Description: " + description);
    }

    // Search functionality
    @Override
    public boolean search(String keyword) {
        if (keyword == null) {
            return false;
        }

        String searchKeyword = keyword.toLowerCase();

        return (productName != null &&
                productName.toLowerCase().contains(searchKeyword))
                || (category != null &&
                category.toLowerCase().contains(searchKeyword))
                || (sellerName != null &&
                sellerName.toLowerCase().contains(searchKeyword));
    }
}