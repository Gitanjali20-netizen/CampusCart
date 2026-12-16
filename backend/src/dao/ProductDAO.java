package dao;

import database.DBConnection;
import model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // =====================================================
    // ADD PRODUCT
    // =====================================================

    public boolean addProduct(Product product) {

        String sql =
                "INSERT INTO products " +
                "(product_name, price, category, product_condition, " +
                "seller_name, seller_id, status, image_url, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, product.getProductName());
            statement.setDouble(2, product.getPrice());
            statement.setString(3, product.getCategory());
            statement.setString(4, product.getCondition());
            statement.setString(5, product.getSellerName());
            statement.setInt(6, product.getSellerId());
            statement.setString(7, "AVAILABLE");
            statement.setString(8, product.getImageUrl());
            statement.setString(9, product.getDescription());

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Product added to database successfully.");
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }


    // =====================================================
    // DISPLAY ALL PRODUCTS
    // =====================================================

    public void displayProducts() {

        String sql = "SELECT * FROM products";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            System.out.println();
            System.out.println("===== PRODUCTS FROM DATABASE =====");

            while (result.next()) {

                System.out.println("Product ID: " +
                        result.getInt("product_id"));

                System.out.println("Product Name: " +
                        result.getString("product_name"));

                System.out.println("Price: ₹" +
                        result.getDouble("price"));

                System.out.println("Category: " +
                        result.getString("category"));

                System.out.println("Condition: " +
                        result.getString("product_condition"));

                System.out.println("Seller: " +
                        result.getString("seller_name"));

                System.out.println("Seller ID: " +
                        result.getInt("seller_id"));

                System.out.println("Status: " +
                        result.getString("status"));

                System.out.println("Image URL: " +
                        result.getString("image_url"));

                System.out.println("Description: " +
                        result.getString("description"));

                System.out.println("-------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // =====================================================
    // UPDATE PRODUCT PRICE
    // =====================================================

    public void updateProductPrice(int productId, double newPrice) {

        String sql =
                "UPDATE products SET price = ? WHERE product_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setDouble(1, newPrice);
            statement.setInt(2, productId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Product updated successfully.");
            } else {
                System.out.println("Product not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // =====================================================
    // DELETE PRODUCT
    // =====================================================

    public void deleteProduct(int productId) {

        String sql =
                "DELETE FROM products WHERE product_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Product deleted successfully.");
            } else {
                System.out.println("Product not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // =====================================================
    // SEARCH PRODUCTS
    // =====================================================

    public List<Product> searchProducts(String keyword) {

        List<Product> products = new ArrayList<>();

        String sql =
                "SELECT * FROM products " +
                "WHERE status = 'AVAILABLE' " +
                "AND (product_name LIKE ? " +
                "OR category LIKE ? " +
                "OR seller_name LIKE ?) " +
                "ORDER BY product_id";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            String searchValue = "%" + keyword + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            ResultSet result = statement.executeQuery();

            while (result.next()) {
                products.add(createProductFromResultSet(result));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }


    // =====================================================
    // GET ALL AVAILABLE PRODUCTS
    // =====================================================

    public List<Product> getAvailableProducts() {

        List<Product> products = new ArrayList<>();

        String sql =
                "SELECT * FROM products " +
                "WHERE status = 'AVAILABLE' " +
                "ORDER BY product_id";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {
                products.add(createProductFromResultSet(result));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }


    // =====================================================
    // GET PRODUCTS OF A PARTICULAR SELLER
    // =====================================================

    public List<Product> getProductsBySeller(int sellerId) {

        List<Product> products = new ArrayList<>();

        String sql =
                "SELECT * FROM products " +
                "WHERE seller_id = ? " +
                "ORDER BY product_id";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, sellerId);

            ResultSet result = statement.executeQuery();

            while (result.next()) {
                products.add(createProductFromResultSet(result));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }


    // =====================================================
    // GET SELLER'S AVAILABLE PRODUCTS
    // =====================================================

    public List<Product> getSellerAvailableProducts(int sellerId) {

        List<Product> products = new ArrayList<>();

        String sql =
                "SELECT * FROM products " +
                "WHERE seller_id = ? " +
                "AND status = 'AVAILABLE' " +
                "ORDER BY product_id";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, sellerId);

            ResultSet result = statement.executeQuery();

            while (result.next()) {
                products.add(createProductFromResultSet(result));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }


    // =====================================================
    // MARK PRODUCT AS SOLD
    // =====================================================

    public boolean markProductAsSold(int productId, int sellerId) {

        String sql =
                "UPDATE products SET status = 'SOLD' " +
                "WHERE product_id = ? " +
                "AND seller_id = ? " +
                "AND status = 'AVAILABLE'";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);
            statement.setInt(2, sellerId);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // OLD MARK AS SOLD METHOD
    // =====================================================

    public boolean markProductAsSold(int productId) {

        String sql =
                "UPDATE products SET status = 'SOLD' " +
                "WHERE product_id = ? " +
                "AND status = 'AVAILABLE'";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // GET PRODUCT BY ID
    // =====================================================

    public Product getProductById(int productId) {

        String sql =
                "SELECT * FROM products WHERE product_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return createProductFromResultSet(result);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    // =====================================================
    // UPDATE PRODUCT STATUS
    // =====================================================

    public boolean updateProductStatus(int productId, String status) {

        String sql =
                "UPDATE products SET status = ? WHERE product_id = ?";

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, status);
            statement.setInt(2, productId);

            return statement.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // =====================================================
    // CREATE PRODUCT FROM DATABASE RESULT
    // =====================================================

    private Product createProductFromResultSet(ResultSet result)
            throws Exception {

        return new Product(
                result.getInt("product_id"),
                result.getString("product_name"),
                result.getDouble("price"),
                result.getString("category"),
                result.getString("product_condition"),
                result.getString("seller_name"),
                result.getString("status"),
                result.getInt("seller_id"),
                result.getString("image_url"),
                result.getString("description")
        );
    }
}