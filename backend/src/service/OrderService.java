package service;

import java.util.ArrayList;

import model.Order;
import dao.OrderDAO;

public class OrderService {

    private ArrayList<Order> orders;
    private OrderDAO orderDAO;

    public OrderService() {

        orders = new ArrayList<>();

        orderDAO = new OrderDAO();
    }


    // =========================================================
    // PLACE ORDER
    // =========================================================

    public int placeOrder(Order order) {

        int generatedOrderId =
                orderDAO.addOrder(order);


        if (generatedOrderId > 0) {

            orders.add(order);

            System.out.println(
                    "Order placed successfully."
            );

            System.out.println(
                    "Order ID: "
                            + generatedOrderId
            );

        } else {

            System.out.println(
                    "Order could not be placed."
            );
        }


        return generatedOrderId;
    }


    // =========================================================
    // DISPLAY ORDERS
    // =========================================================

    public void displayOrders() {

        System.out.println(
                "===== ALL ORDERS ====="
        );


        if (orders.isEmpty()) {

            System.out.println(
                    "No orders available."
            );

            return;
        }


        for (Order order : orders) {

            order.displayOrder();

            System.out.println(
                    "-------------------------"
            );
        }
    }


    // =========================================================
    // FIND ORDER
    // =========================================================

    public Order findOrderById(
            int orderId
    ) {

        for (Order order : orders) {

            if (
                    order.getOrderId()
                    == orderId
            ) {

                return order;
            }
        }


        return null;
    }


    // =========================================================
    // GET ORDER COUNT
    // =========================================================

    public int getOrderCount() {

        return orders.size();
    }
}