package service;

import model.Cart;
import model.Product;

public class CartService {

    private Cart cart;

    public CartService() {
        cart = new Cart();
    }

    public void addToCart(Product product, int quantity) {

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }

        cart.addProduct(product, quantity);

        System.out.println("Product added to shopping cart.");
    }

    public void removeFromCart(int productId) {

        cart.removeProduct(productId);
    }

    public void updateCartQuantity(int productId, int quantity) {

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return;
        }

        cart.updateQuantity(productId, quantity);
    }

    public void displayCart() {

        cart.displayCart();
    }

    public double getCartTotal() {

        return cart.calculateTotal();
    }

    public Cart getCart() {

        return cart;
    }
}