package model;

import java.util.ArrayList;

public class Cart {

    private ArrayList<CartItem> cartItems;

    public Cart() {
        cartItems = new ArrayList<>();
    }

    // Add product to cart
    public void addProduct(Product product, int quantity) {

        CartItem item = new CartItem(product, quantity);
        cartItems.add(item);

        System.out.println(product.getProductName()
                + " added to cart.");
    }

    // Remove product from cart
    public void removeProduct(int productId) {

        for (CartItem item : cartItems) {

            if (item.getProduct().getProductId() == productId) {

                cartItems.remove(item);

                System.out.println("Product removed from cart.");
                return;
            }
        }

        System.out.println("Product not found in cart.");
    }

    // Update quantity
    public void updateQuantity(int productId, int quantity) {

        for (CartItem item : cartItems) {

            if (item.getProduct().getProductId() == productId) {

                item.setQuantity(quantity);

                System.out.println("Quantity updated.");
                return;
            }
        }

        System.out.println("Product not found in cart.");
    }

    // Calculate total
    public double calculateTotal() {

        double total = 0;

        for (CartItem item : cartItems) {

            total += item.getTotalPrice();
        }

        return total;
    }

    // Display cart
    public void displayCart() {

        System.out.println("===== SHOPPING CART =====");

        if (cartItems.isEmpty()) {

            System.out.println("Cart is empty.");
            return;
        }

        for (CartItem item : cartItems) {

            item.displayCartItem();
            System.out.println("-------------------------");
        }

        System.out.println("Cart Total: ₹" + calculateTotal());
    }
}