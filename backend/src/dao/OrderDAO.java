package dao;

import database.DBConnection;
import model.Order;
import model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;

public class OrderDAO {

    // ==============================
    // ADD COMPLETE ORDER
    // ==============================

    public int addOrder(Order order) {

        Connection connection = null;

        try {

            connection = DBConnection.getConnection();

            connection.setAutoCommit(false);

            // --------------------------------
            // STEP 1: CHECK PRODUCTS
            // --------------------------------

            for (OrderItem item : order.getOrderItems()) {

                String checkProduct =
                        "SELECT status, seller_id " +
                        "FROM products " +
                        "WHERE product_id = ? " +
                        "FOR UPDATE";

                try (PreparedStatement statement =
                             connection.prepareStatement(checkProduct)) {

                    statement.setInt(
                            1,
                            item.getProduct().getProductId()
                    );

                    ResultSet result = statement.executeQuery();

                    if (!result.next()) {

                        throw new SQLException(
                                "Product not found: "
                                + item.getProduct().getProductId()
                        );
                    }

                    String status =
                            result.getString("status");

                    int sellerId =
                            result.getInt("seller_id");

                    // Product already sold
                    if (!"AVAILABLE".equalsIgnoreCase(status)) {

                        throw new SQLException(
                                "Product is no longer available: "
                                + item.getProduct().getProductName()
                        );
                    }

                    // Seller cannot buy own product
                    if (sellerId == order.getBuyer().getUserId()) {

                        throw new SQLException(
                                "You cannot buy your own product."
                        );
                    }
                }
            }

            // --------------------------------
            // STEP 2: INSERT ORDER
            // --------------------------------

            String orderSQL =
                    "INSERT INTO orders " +
                    "(user_id, order_date, total_amount, status, " +
                    "delivery_address, phone, payment_method, " +
                    "estimated_delivery) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            int generatedOrderId = -1;

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 orderSQL,
                                 Statement.RETURN_GENERATED_KEYS
                         )) {

                statement.setInt(
                        1,
                        order.getBuyer().getUserId()
                );

                statement.setDate(
                        2,
                        new Date(System.currentTimeMillis())
                );

                statement.setDouble(
                        3,
                        order.getTotalAmount()
                );

                statement.setString(
                        4,
                        order.getStatus()
                );

                statement.setString(
                        5,
                        order.getDeliveryAddress()
                );

                statement.setString(
                        6,
                        order.getPhone()
                );

                statement.setString(
                        7,
                        order.getPaymentMethod()
                );

                statement.setString(
                        8,
                        order.getEstimatedDelivery()
                );

                statement.executeUpdate();

                ResultSet keys =
                        statement.getGeneratedKeys();

                if (keys.next()) {

                    generatedOrderId =
                            keys.getInt(1);
                }
            }

            if (generatedOrderId == -1) {

                throw new SQLException(
                        "Order ID could not be generated."
                );
            }

            // --------------------------------
            // STEP 3: INSERT ORDER ITEMS
            // --------------------------------

            String itemSQL =
                    "INSERT INTO order_items " +
                    "(order_id, product_id, quantity, price) " +
                    "VALUES (?, ?, ?, ?)";

            try (PreparedStatement statement =
                         connection.prepareStatement(itemSQL)) {

                for (OrderItem item :
                        order.getOrderItems()) {

                    statement.setInt(
                            1,
                            generatedOrderId
                    );

                    statement.setInt(
                            2,
                            item.getProduct()
                                    .getProductId()
                    );

                    statement.setInt(
                            3,
                            item.getQuantity()
                    );

                    statement.setDouble(
                            4,
                            item.getPrice()
                    );

                    statement.addBatch();
                }

                statement.executeBatch();
            }

            // --------------------------------
            // STEP 4: MARK PRODUCTS SOLD
            // --------------------------------

            String soldSQL =
                    "UPDATE products " +
                    "SET status = 'SOLD' " +
                    "WHERE product_id = ? " +
                    "AND status = 'AVAILABLE'";

            try (PreparedStatement statement =
                         connection.prepareStatement(soldSQL)) {

                for (OrderItem item :
                        order.getOrderItems()) {

                    statement.setInt(
                            1,
                            item.getProduct()
                                    .getProductId()
                    );

                    int rows =
                            statement.executeUpdate();

                    if (rows == 0) {

                        throw new SQLException(
                                "Product became unavailable."
                        );
                    }
                }
            }

            // --------------------------------
            // STEP 5: COMMIT
            // --------------------------------

            connection.commit();

            order.setOrderId(generatedOrderId);

            System.out.println(
                    "Order and order items added successfully."
            );

            return generatedOrderId;

        } catch (Exception e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            System.out.println(
                    "Failed to place order."
            );

            e.printStackTrace();

            return -1;

        } finally {

            if (connection != null) {

                try {

                    connection.setAutoCommit(true);
                    connection.close();

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // ==============================
    // DISPLAY ORDERS
    // ==============================

    public void displayOrders() {

        String sql = "SELECT * FROM orders";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet result =
                        statement.executeQuery()
        ) {

            System.out.println();
            System.out.println(
                    "===== ORDERS FROM DATABASE ====="
            );

            while (result.next()) {

                System.out.println(
                        "Order ID: "
                                + result.getInt("order_id")
                );

                System.out.println(
                        "User ID: "
                                + result.getInt("user_id")
                );

                System.out.println(
                        "Order Date: "
                                + result.getDate("order_date")
                );

                System.out.println(
                        "Total Amount: ₹"
                                + result.getDouble("total_amount")
                );

                System.out.println(
                        "Status: "
                                + result.getString("status")
                );

                System.out.println(
                        "Delivery Address: "
                                + result.getString(
                                        "delivery_address"
                                )
                );

                System.out.println(
                        "Phone: "
                                + result.getString("phone")
                );

                System.out.println(
                        "Payment: "
                                + result.getString(
                                        "payment_method"
                                )
                );

                System.out.println(
                        "Estimated Delivery: "
                                + result.getString(
                                        "estimated_delivery"
                                )
                );

                System.out.println(
                        "-------------------------"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ==============================
    // UPDATE ORDER STATUS
    // ==============================

    public void updateOrderStatus(
            int orderId,
            String newStatus
    ) {

        String sql =
                "UPDATE orders " +
                "SET status = ? " +
                "WHERE order_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    newStatus
            );

            statement.setInt(
                    2,
                    orderId
            );

            int rows =
                    statement.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Order updated successfully."
                );

            } else {

                System.out.println(
                        "Order not found."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }

    // ==============================
    // DELETE ORDER
    // ==============================

    public void deleteOrder(int orderId) {

        String sql =
                "DELETE FROM orders " +
                "WHERE order_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    orderId
            );

            int rows =
                    statement.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "Order deleted successfully."
                );

            } else {

                System.out.println(
                        "Order not found."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}