package model;

public class HostelItem extends Product {

    private String itemType;
    private String size;

    public HostelItem(int productId, String productName,
                      double price, String condition,
                      String sellerName, String itemType,
                      String size) {

        super(productId, productName, price,
              "Hostel Items", condition, sellerName);

        this.itemType = itemType;
        this.size = size;
    }

    public String getItemType() {
        return itemType;
    }

    public String getSize() {
        return size;
    }

    @Override
    public void displayProduct() {

        System.out.println("===== HOSTEL ITEM DETAILS =====");
        System.out.println("Product Name: " + getProductName());
        System.out.println("Price: ₹" + getPrice());
        System.out.println("Category: " + getCategory());
        System.out.println("Condition: " + getCondition());
        System.out.println("Seller: " + getSellerName());
        System.out.println("Item Type: " + itemType);
        System.out.println("Size: " + size);
    }
}
