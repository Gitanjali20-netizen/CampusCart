package service;

import java.util.ArrayList;

import model.Product;
import dao.ProductDAO;

public class ProductService {

    private ArrayList<Product> products;
    private ProductDAO productDAO;

    public ProductService() {
        products = new ArrayList<>();
        productDAO = new ProductDAO();
    }

    // Add product to database
    public void addProduct(Product product) {

        products.add(product);

        productDAO.addProduct(product);

        System.out.println("Product added successfully.");
    }

    // Display products from local list
    public void displayProducts() {

        System.out.println("===== ALL PRODUCTS =====");

        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        for (Product product : products) {
            product.displayProduct();
            System.out.println("-------------------------");
        }
    }

    // Find product from local list
    public Product findProductById(int productId) {

        for (Product product : products) {

            if (product.getProductId() == productId) {
                return product;
            }
        }

        return null;
    }

    // Search products
    public void searchProducts(String keyword) {

        System.out.println("===== SEARCH RESULTS =====");

        boolean found = false;

        for (Product product : products) {

            if (product.search(keyword)) {

                product.displayProduct();

                System.out.println("-------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching products found.");
        }
    }
}