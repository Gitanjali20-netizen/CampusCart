package api;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import dao.ProductDAO;
import dao.UserDAO;
import dao.ReviewDAO;

import database.DBConnection;

import model.Order;
import model.Product;
import model.User;
import model.Review;

import service.OrderService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.net.InetSocketAddress;
import java.net.URLDecoder;

import java.nio.charset.StandardCharsets;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

public class CampusCartServer {

    private static final int PORT = 8080;

    private static final String CAMPUS_ADDRESS_1 =
            "Boat Club, VIT Bibwewadi Campus";

    private static final String CAMPUS_ADDRESS_2 =
            "-2, VIT Bibwewadi Campus";

    private static final String COD =
            "Cash on Delivery";

    private static final String DELIVERY_TIME =
            "3-5 Days";


    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) throws Exception {

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(PORT),
                        0
                );

        server.createContext(
                "/api",
                CampusCartServer::handleRequest
        );

        server.setExecutor(null);

        System.out.println(
                "======================================"
        );

        System.out.println(
                "CampusCart Server Started Successfully"
        );

        System.out.println(
                "API: http://localhost:8080/api/products"
        );

        System.out.println(
                "======================================"
        );

        server.start();
    }


    // =========================================================
    // MAIN REQUEST HANDLER
    // =========================================================

    private static void handleRequest(
            HttpExchange exchange
    ) throws IOException {

        addCorsHeaders(exchange);

        String method =
                exchange.getRequestMethod();

        String path =
                exchange.getRequestURI().getPath();

        System.out.println(
                method + " " + path
        );

        if (method.equalsIgnoreCase("OPTIONS")) {

            sendResponse(
                    exchange,
                    200,
                    "{\"success\":true}"
            );

            return;
        }


        // REGISTER
        if (
                method.equalsIgnoreCase("POST")
                &&
                path.equals("/api/register")
        ) {

            handleRegister(exchange);
            return;
        }


        // LOGIN
        if (
                method.equalsIgnoreCase("POST")
                &&
                path.equals("/api/login")
        ) {

            handleLogin(exchange);
            return;
        }


        // PLACE ORDER
        if (
                method.equalsIgnoreCase("POST")
                &&
                path.equals("/api/orders")
        ) {

            handlePlaceOrder(exchange);
            return;
        }


        // MARK PRODUCT AS SOLD
        if (
                method.equalsIgnoreCase("PUT")
                &&
                path.matches("/api/products/\\d+/sold")
        ) {

            handleMarkProductSold(exchange, path);
            return;
        }


        // SELLER PRODUCTS
        if (
                method.equalsIgnoreCase("GET")
                &&
                path.matches("/api/products/seller/\\d+")
        ) {

            handleSellerProducts(exchange, path);
            return;
        }


        // ADD PRODUCT REVIEW
        if (
                method.equalsIgnoreCase("POST")
                &&
                path.matches("/api/products/\\d+/reviews")
        ) {

            handleAddReview(exchange, path);
            return;
        }


        // GET PRODUCT REVIEWS
        if (
                method.equalsIgnoreCase("GET")
                &&
                path.matches("/api/products/\\d+/reviews")
        ) {

            handleReviews(exchange, path);
            return;
        }


        // SINGLE PRODUCT
        if (
                method.equalsIgnoreCase("GET")
                &&
                path.matches("/api/products/\\d+")
        ) {

            handleSingleProduct(exchange, path);
            return;
        }


        // GET ALL PRODUCTS
        if (
                method.equalsIgnoreCase("GET")
                &&
                path.equals("/api/products")
        ) {

            handleProducts(exchange);
            return;
        }


        // ADD PRODUCT
        if (
                method.equalsIgnoreCase("POST")
                &&
                path.equals("/api/products")
        ) {

            handleAddProduct(exchange);
            return;
        }


        sendResponse(
                exchange,
                404,
                "{\"success\":false,\"message\":\"API endpoint not found\"}"
        );
    }


    // =========================================================
    // PLACE ORDER
    // =========================================================

    private static void handlePlaceOrder(
            HttpExchange exchange
    ) throws IOException {

        try {

            String body =
                    readRequestBody(exchange);

            String userIdValue =
                    getJsonValue(body, "userId");

            if (
                    userIdValue == null
                    ||
                    userIdValue.trim().isEmpty()
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"User ID is required\"}"
                );

                return;
            }

            int userId =
                    Integer.parseInt(userIdValue);

            User buyer =
                    findUserById(userId);

            if (buyer == null) {

                sendResponse(
                        exchange,
                        404,
                        "{\"success\":false,\"message\":\"Buyer not found\"}"
                );

                return;
            }

            String deliveryAddress =
                    getJsonValue(
                            body,
                            "deliveryAddress"
                    );

            if (
                    deliveryAddress == null
                    ||
                    deliveryAddress.trim().isEmpty()
            ) {

                deliveryAddress =
                        getJsonValue(body, "address");
            }

            if (
                    deliveryAddress == null
                    ||
                    deliveryAddress.trim().isEmpty()
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Delivery address is required\"}"
                );

                return;
            }

            if (
                    !deliveryAddress.equals(CAMPUS_ADDRESS_1)
                    &&
                    !deliveryAddress.equals(CAMPUS_ADDRESS_2)
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Please select a valid CampusCart delivery address\"}"
                );

                return;
            }

            String phone =
                    getJsonValue(body, "phone");

            if (
                    phone == null
                    ||
                    phone.trim().isEmpty()
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Phone number is required\"}"
                );

                return;
            }

            String paymentMethod =
                    getJsonValue(
                            body,
                            "paymentMethod"
                    );

            if (
                    paymentMethod == null
                    ||
                    paymentMethod.trim().isEmpty()
            ) {

                paymentMethod = COD;
            }

            if (
                    !paymentMethod.equalsIgnoreCase(COD)
                    &&
                    !paymentMethod.equalsIgnoreCase("COD")
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Only Cash on Delivery is currently available\"}"
                );

                return;
            }

            Order order =
                    new Order(0, buyer);

            order.setDeliveryAddress(
                    deliveryAddress
            );

            order.setPhone(phone);

            order.setPaymentMethod(COD);

            order.setEstimatedDelivery(
                    DELIVERY_TIME
            );

            order.setStatus("Placed");

            ArrayList<CartOrderItem> cartItems =
                    parseCartItems(body);

            if (cartItems.isEmpty()) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Your cart is empty\"}"
                );

                return;
            }

            ProductDAO productDAO =
                    new ProductDAO();

            for (
                    CartOrderItem cartItem :
                    cartItems
            ) {

                Product product =
                        productDAO.getProductById(
                                cartItem.productId
                        );

                if (product == null) {

                    sendResponse(
                            exchange,
                            404,
                            "{\"success\":false,\"message\":\"One of the selected products was not found\"}"
                    );

                    return;
                }

                if (
                        !"AVAILABLE".equalsIgnoreCase(
                                product.getStatus()
                        )
                ) {

                    sendResponse(
                            exchange,
                            409,
                            "{\"success\":false,\"message\":\"One of the selected products is no longer available\"}"
                    );

                    return;
                }

                if (cartItem.quantity <= 0) {

                    sendResponse(
                            exchange,
                            400,
                            "{\"success\":false,\"message\":\"Invalid product quantity\"}"
                    );

                    return;
                }

                if (
                        product.getSellerId()
                        == userId
                ) {

                    sendResponse(
                            exchange,
                            400,
                            "{\"success\":false,\"message\":\"You cannot buy your own product: "
                                    + escapeJson(
                                    product.getProductName()
                            )
                                    + "\"}"
                    );

                    return;
                }

                order.addOrderItem(
                        product,
                        cartItem.quantity
                );
            }

            OrderService orderService =
                    new OrderService();

            int orderId =
                    orderService.placeOrder(order);

            if (orderId <= 0) {

                sendResponse(
                        exchange,
                        409,
                        "{\"success\":false,\"message\":\"Order could not be placed. One or more products may have been sold already.\"}"
                );

                return;
            }

            String json =
                    "{"
                    +
                    "\"success\":true,"
                    +
                    "\"message\":\"Order placed successfully\","
                    +
                    "\"orderId\":" + orderId + ","
                    +
                    "\"status\":\"Placed\","
                    +
                    "\"paymentMethod\":\""
                    + escapeJson(COD) + "\","
                    +
                    "\"deliveryAddress\":\""
                    + escapeJson(deliveryAddress) + "\","
                    +
                    "\"phone\":\""
                    + escapeJson(phone) + "\","
                    +
                    "\"estimatedDelivery\":\""
                    + escapeJson(DELIVERY_TIME) + "\","
                    +
                    "\"totalAmount\":"
                    + order.getTotalAmount()
                    +
                    "}";

            sendResponse(exchange, 200, json);

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Error while placing order\"}"
            );
        }
    }


    // =========================================================
    // CART ORDER ITEM
    // =========================================================

    private static class CartOrderItem {

        int productId;
        int quantity;

        CartOrderItem(
                int productId,
                int quantity
        ) {

            this.productId = productId;
            this.quantity = quantity;
        }
    }


    // =========================================================
    // PARSE CART ITEMS
    // =========================================================

    private static ArrayList<CartOrderItem>
    parseCartItems(
            String body
    ) {

        ArrayList<CartOrderItem> items =
                new ArrayList<>();

        if (
                body == null
                ||
                body.isEmpty()
        ) {

            return items;
        }

        int itemsIndex =
                body.indexOf("\"items\"");

        if (itemsIndex == -1) {
            return items;
        }

        int arrayStart =
                body.indexOf(
                        "[",
                        itemsIndex
                );

        int arrayEnd =
                body.indexOf(
                        "]",
                        arrayStart
                );

        if (
                arrayStart == -1
                ||
                arrayEnd == -1
        ) {

            return items;
        }

        String itemsJson =
                body.substring(
                        arrayStart + 1,
                        arrayEnd
                );

        String[] itemObjects =
                itemsJson.split(
                        "\\},\\s*\\{"
                );

        for (
                String item :
                itemObjects
        ) {

            String cleanItem =
                    item.replace("{", "")
                            .replace("}", "");

            String productIdValue =
                    getJsonValue(
                            "{"
                                    + cleanItem
                                    + "}",
                            "productId"
                    );

            String quantityValue =
                    getJsonValue(
                            "{"
                                    + cleanItem
                                    + "}",
                            "quantity"
                    );

            if (
                    productIdValue == null
                    ||
                    quantityValue == null
            ) {

                continue;
            }

            try {

                int productId =
                        Integer.parseInt(
                                productIdValue
                        );

                int quantity =
                        Integer.parseInt(
                                quantityValue
                        );

                items.add(
                        new CartOrderItem(
                                productId,
                                quantity
                        )
                );

            } catch (
                    NumberFormatException e
            ) {
                // Ignore invalid item
            }
        }

        return items;
    }


    // =========================================================
    // FIND USER BY ID
    // =========================================================

    private static User findUserById(
            int userId
    ) {

        String sql =
                "SELECT * FROM users WHERE user_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            ResultSet result =
                    statement.executeQuery();

            if (result.next()) {

                return new User(
                        result.getInt("user_id"),
                        result.getString("name"),
                        result.getString("email"),
                        result.getString("password"),
                        result.getString("student_id"),
                        result.getString("college_name")
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }


    // =========================================================
    // GET PRODUCTS
    // =========================================================

    private static void handleProducts(
            HttpExchange exchange
    ) throws IOException {

        try {

            String query =
                    exchange.getRequestURI()
                            .getQuery();

            ProductDAO productDAO =
                    new ProductDAO();

            List<Product> products;

            if (
                    query != null
                    &&
                    query.startsWith("search=")
            ) {

                String keyword =
                        query.substring(7);

                keyword =
                        URLDecoder.decode(
                                keyword,
                                StandardCharsets.UTF_8
                        );

                products =
                        productDAO.searchProducts(
                                keyword
                        );

            } else {

                products =
                        productDAO.getAvailableProducts();
            }

            StringBuilder json =
                    new StringBuilder();

            json.append("[");

            for (
                    int i = 0;
                    i < products.size();
                    i++
            ) {

                json.append(
                        productToJson(
                                products.get(i)
                        )
                );

                if (
                        i < products.size() - 1
                ) {

                    json.append(",");
                }
            }

            json.append("]");

            sendResponse(
                    exchange,
                    200,
                    json.toString()
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Unable to load products\"}"
            );
        }
    }


    // =========================================================
    // GET SINGLE PRODUCT
    // =========================================================

    private static void handleSingleProduct(
            HttpExchange exchange,
            String path
    ) throws IOException {

        try {

            String[] parts =
                    path.split("/");

            int productId =
                    Integer.parseInt(parts[3]);

            ProductDAO productDAO =
                    new ProductDAO();

            Product product =
                    productDAO.getProductById(productId);

            if (product == null) {

                sendResponse(
                        exchange,
                        404,
                        "{\"success\":false,\"message\":\"Product not found\"}"
                );

                return;
            }

            sendResponse(
                    exchange,
                    200,
                    productToJson(product)
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Unable to load product\"}"
            );
        }
    }


    // =========================================================
    // GET SELLER PRODUCTS
    // =========================================================

    private static void handleSellerProducts(
            HttpExchange exchange,
            String path
    ) throws IOException {

        try {

            String[] parts =
                    path.split("/");

            int sellerId =
                    Integer.parseInt(parts[4]);

            ProductDAO productDAO =
                    new ProductDAO();

            List<Product> products =
                    productDAO.getProductsBySeller(sellerId);

            StringBuilder json =
                    new StringBuilder();

            json.append("[");

            for (
                    int i = 0;
                    i < products.size();
                    i++
            ) {

                json.append(
                        productToJson(
                                products.get(i)
                        )
                );

                if (
                        i < products.size() - 1
                ) {

                    json.append(",");
                }
            }

            json.append("]");

            sendResponse(
                    exchange,
                    200,
                    json.toString()
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Unable to load seller products\"}"
            );
        }
    }


    // =========================================================
    // ADD PRODUCT
    // =========================================================

    private static void handleAddProduct(
            HttpExchange exchange
    ) throws IOException {

        try {

            String body =
                    readRequestBody(exchange);

            String productName =
                    getJsonValue(body, "productName");

            String sellerName =
                    getJsonValue(body, "sellerName");

            String category =
                    getJsonValue(body, "category");

            String condition =
                    getJsonValue(body, "condition");

            String priceValue =
                    getJsonValue(body, "price");

            String sellerIdValue =
                    getJsonValue(body, "sellerId");

            String imageUrl =
                    getJsonValue(body, "imageUrl");

            String description =
                    getJsonValue(body, "description");

            if (
                    productName == null
                    ||
                    productName.isEmpty()
            ) {

                productName =
                        getJsonValue(body, "name");
            }

            if (
                    sellerName == null
                    ||
                    sellerName.isEmpty()
            ) {

                sellerName =
                        getJsonValue(body, "seller");
            }

            if (
                    productName == null
                    ||
                    sellerName == null
                    ||
                    priceValue == null
                    ||
                    category == null
                    ||
                    condition == null
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Required product information is missing\"}"
                );

                return;
            }

            double price =
                    Double.parseDouble(priceValue);

            int sellerId = 0;

            if (
                    sellerIdValue != null
                    &&
                    !sellerIdValue.isEmpty()
            ) {

                sellerId =
                        Integer.parseInt(sellerIdValue);
            }

            if (imageUrl == null) {
                imageUrl = "";
            }

            if (description == null) {
                description = "";
            }

            Product product =
                    new Product(
                            0,
                            productName,
                            price,
                            category,
                            condition,
                            sellerName,
                            "AVAILABLE",
                            sellerId,
                            imageUrl,
                            description
                    );

            ProductDAO productDAO =
                    new ProductDAO();

            boolean success =
                    productDAO.addProduct(product);

            if (success) {

                sendResponse(
                        exchange,
                        200,
                        "{\"success\":true,\"message\":\"Product added successfully\"}"
                );

            } else {

                sendResponse(
                        exchange,
                        500,
                        "{\"success\":false,\"message\":\"Product could not be added\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Error while adding product\"}"
            );
        }
    }


    // =========================================================
    // MARK PRODUCT AS SOLD
    // =========================================================

    private static void handleMarkProductSold(
            HttpExchange exchange,
            String path
    ) throws IOException {

        try {

            String[] parts =
                    path.split("/");

            int productId =
                    Integer.parseInt(parts[3]);

            String body =
                    readRequestBody(exchange);

            String sellerIdValue =
                    getJsonValue(body, "sellerId");

            if (
                    sellerIdValue == null
                    ||
                    sellerIdValue.trim().isEmpty()
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Seller ID is required\"}"
                );

                return;
            }

            int sellerId =
                    Integer.parseInt(sellerIdValue);

            ProductDAO productDAO =
                    new ProductDAO();

            boolean success =
                    productDAO.markProductAsSold(
                            productId,
                            sellerId
                    );

            if (success) {

                sendResponse(
                        exchange,
                        200,
                        "{\"success\":true,\"message\":\"Product marked as SOLD successfully\"}"
                );

            } else {

                sendResponse(
                        exchange,
                        403,
                        "{\"success\":false,\"message\":\"Product not found, already sold, or you are not the seller\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Unable to mark product as SOLD\"}"
            );
        }
    }


    // =========================================================
    // REGISTER
    // =========================================================

    private static void handleRegister(
            HttpExchange exchange
    ) throws IOException {

        try {

            String body =
                    readRequestBody(exchange);

            String name =
                    getJsonValue(body, "name");

            String email =
                    getJsonValue(body, "email");

            String password =
                    getJsonValue(body, "password");

            String studentId =
                    getJsonValue(body, "studentId");

            String collegeName =
                    getJsonValue(body, "collegeName");

            if (
                    name == null
                    ||
                    email == null
                    ||
                    password == null
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Name, email and password are required\"}"
                );

                return;
            }

            UserDAO userDAO =
                    new UserDAO();

            if (userDAO.emailExists(email)) {

                sendResponse(
                        exchange,
                        409,
                        "{\"success\":false,\"message\":\"Email already registered\"}"
                );

                return;
            }

            User user =
                    new User(
                            0,
                            name,
                            email,
                            password,
                            studentId,
                            collegeName
                    );

            boolean success =
                    userDAO.addUser(user);

            if (success) {

                sendResponse(
                        exchange,
                        200,
                        "{\"success\":true,\"message\":\"Registration successful\"}"
                );

            } else {

                sendResponse(
                        exchange,
                        500,
                        "{\"success\":false,\"message\":\"Registration failed\"}"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Registration error\"}"
            );
        }
    }


    // =========================================================
    // LOGIN
    // =========================================================

    private static void handleLogin(
            HttpExchange exchange
    ) throws IOException {

        try {

            String body =
                    readRequestBody(exchange);

            String email =
                    getJsonValue(body, "email");

            String password =
                    getJsonValue(body, "password");

            if (
                    email == null
                    ||
                    password == null
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Email and password are required\"}"
                );

                return;
            }

            UserDAO userDAO =
                    new UserDAO();

            User user =
                    userDAO.findUser(
                            email,
                            password
                    );

            if (user == null) {

                sendResponse(
                        exchange,
                        401,
                        "{\"success\":false,\"message\":\"Invalid email or password\"}"
                );

                return;
            }

            String json =
                    "{"
                    +
                    "\"success\":true,"
                    +
                    "\"message\":\"Login successful\","
                    +
                    "\"user\":{"
                    +
                    "\"userId\":"
                    +
                    user.getUserId()
                    +
                    ","
                    +
                    "\"name\":\""
                    +
                    escapeJson(user.getName())
                    +
                    "\","
                    +
                    "\"email\":\""
                    +
                    escapeJson(user.getEmail())
                    +
                    "\","
                    +
                    "\"studentId\":\""
                    +
                    escapeJson(user.getStudentId())
                    +
                    "\","
                    +
                    "\"collegeName\":\""
                    +
                    escapeJson(user.getCollegeName())
                    +
                    "\""
                    +
                    "}"
                    +
                    "}";

            sendResponse(
                    exchange,
                    200,
                    json
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Login error\"}"
            );
        }
    }


    // =========================================================
    // ADD PRODUCT REVIEW
    // =========================================================

    private static void handleAddReview(
            HttpExchange exchange,
            String path
    ) throws IOException {

        try {

            String[] parts =
                    path.split("/");

            int productId =
                    Integer.parseInt(parts[3]);

            String body =
                    readRequestBody(exchange);

            String userIdValue =
                    getJsonValue(body, "userId");

            String ratingValue =
                    getJsonValue(body, "rating");

            String comment =
                    getJsonValue(body, "comment");

            if (
                    userIdValue == null
                    ||
                    ratingValue == null
                    ||
                    comment == null
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"User ID, rating and comment are required\"}"
                );

                return;
            }

            int userId =
                    Integer.parseInt(userIdValue);

            int rating =
                    Integer.parseInt(ratingValue);

            if (
                    rating < 1
                    ||
                    rating > 5
            ) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Rating must be between 1 and 5\"}"
                );

                return;
            }

            if (comment.trim().isEmpty()) {

                sendResponse(
                        exchange,
                        400,
                        "{\"success\":false,\"message\":\"Review comment cannot be empty\"}"
                );

                return;
            }

            User reviewer =
                    findUserById(userId);

            if (reviewer == null) {

                sendResponse(
                        exchange,
                        404,
                        "{\"success\":false,\"message\":\"User not found. Please login again.\"}"
                );

                return;
            }

            ProductDAO productDAO =
                    new ProductDAO();

            Product product =
                    productDAO.getProductById(productId);

            if (product == null) {

                sendResponse(
                        exchange,
                        404,
                        "{\"success\":false,\"message\":\"Product not found\"}"
                );

                return;
            }

            if (product.getSellerId() == userId) {

                sendResponse(
                        exchange,
                        403,
                        "{\"success\":false,\"message\":\"You cannot review your own product\"}"
                );

                return;
            }

            Review review =
                    new Review(
                            0,
                            reviewer,
                            product,
                            rating,
                            comment.trim()
                    );

            ReviewDAO reviewDAO =
                    new ReviewDAO();

            boolean success =
                    reviewDAO.saveReview(review);

            if (success) {

                sendResponse(
                        exchange,
                        201,
                        "{\"success\":true,\"message\":\"Review submitted successfully\"}"
                );

            } else {

                sendResponse(
                        exchange,
                        500,
                        "{\"success\":false,\"message\":\"Unable to save review\"}"
                );
            }

        } catch (NumberFormatException e) {

            sendResponse(
                    exchange,
                    400,
                    "{\"success\":false,\"message\":\"Invalid user ID, product ID or rating\"}"
            );

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Error while submitting review\"}"
            );
        }
    }


    // =========================================================
    // GET PRODUCT REVIEWS
    // =========================================================

    private static void handleReviews(
            HttpExchange exchange,
            String path
    ) throws IOException {

        try {

            String[] parts =
                    path.split("/");

            int productId =
                    Integer.parseInt(parts[3]);

            String sql =
                    "SELECT "
                    +
                    "r.review_id, "
                    +
                    "r.product_id, "
                    +
                    "r.user_id, "
                    +
                    "r.rating, "
                    +
                    "r.comment, "
                    +
                    "u.name "
                    +
                    "FROM reviews r "
                    +
                    "LEFT JOIN users u "
                    +
                    "ON r.user_id = u.user_id "
                    +
                    "WHERE r.product_id = ? "
                    +
                    "ORDER BY r.review_id DESC";

            try (
                    Connection connection =
                            DBConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
            ) {

                statement.setInt(1, productId);

                ResultSet result =
                        statement.executeQuery();

                StringBuilder json =
                        new StringBuilder();

                json.append("[");

                boolean first = true;

                while (result.next()) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    String userName =
                            result.getString("name");

                    if (userName == null) {
                        userName = "Student";
                    }

                    String comment =
                            result.getString("comment");

                    if (comment == null) {
                        comment = "";
                    }

                    json.append("{");

                    json.append(
                            "\"reviewId\":"
                    );

                    json.append(
                            result.getInt("review_id")
                    );

                    json.append(",");

                    json.append(
                            "\"productId\":"
                    );

                    json.append(
                            result.getInt("product_id")
                    );

                    json.append(",");

                    json.append(
                            "\"userId\":"
                    );

                    json.append(
                            result.getInt("user_id")
                    );

                    json.append(",");

                    json.append(
                            "\"rating\":"
                    );

                    json.append(
                            result.getInt("rating")
                    );

                    json.append(",");

                    json.append(
                            "\"comment\":\""
                    );

                    json.append(
                            escapeJson(comment)
                    );

                    json.append("\",");

                    json.append(
                            "\"userName\":\""
                    );

                    json.append(
                            escapeJson(userName)
                    );

                    json.append("\"");

                    json.append("}");
                }

                json.append("]");

                sendResponse(
                        exchange,
                        200,
                        json.toString()
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(
                    exchange,
                    500,
                    "{\"success\":false,\"message\":\"Unable to load reviews\"}"
            );
        }
    }


    // =========================================================
    // PRODUCT → JSON
    // =========================================================

    private static String productToJson(
            Product product
    ) {

        return "{"
                +
                "\"id\":"
                +
                product.getProductId()
                +
                ","
                +
                "\"productId\":"
                +
                product.getProductId()
                +
                ","
                +
                "\"name\":\""
                +
                escapeJson(product.getProductName())
                +
                "\","
                +
                "\"productName\":\""
                +
                escapeJson(product.getProductName())
                +
                "\","
                +
                "\"price\":"
                +
                product.getPrice()
                +
                ","
                +
                "\"category\":\""
                +
                escapeJson(product.getCategory())
                +
                "\","
                +
                "\"condition\":\""
                +
                escapeJson(product.getCondition())
                +
                "\","
                +
                "\"seller\":\""
                +
                escapeJson(product.getSellerName())
                +
                "\","
                +
                "\"sellerName\":\""
                +
                escapeJson(product.getSellerName())
                +
                "\","
                +
                "\"sellerId\":"
                +
                product.getSellerId()
                +
                ","
                +
                "\"status\":\""
                +
                escapeJson(product.getStatus())
                +
                "\","
                +
                "\"imageUrl\":\""
                +
                escapeJson(product.getImageUrl())
                +
                "\","
                +
                "\"description\":\""
                +
                escapeJson(product.getDescription())
                +
                "\""
                +
                "}";
    }


    // =========================================================
    // READ REQUEST BODY
    // =========================================================

    private static String readRequestBody(
            HttpExchange exchange
    ) throws IOException {

        InputStream inputStream =
                exchange.getRequestBody();

        byte[] data =
                inputStream.readAllBytes();

        return new String(
                data,
                StandardCharsets.UTF_8
        );
    }


    // =========================================================
    // SIMPLE JSON VALUE READER
    // =========================================================

    private static String getJsonValue(
            String json,
            String key
    ) {

        if (
                json == null
                ||
                key == null
        ) {

            return null;
        }

        String search =
                "\"" + key + "\"";

        int keyIndex =
                json.indexOf(search);

        if (keyIndex == -1) {
            return null;
        }

        int colonIndex =
                json.indexOf(":", keyIndex);

        if (colonIndex == -1) {
            return null;
        }

        int start =
                colonIndex + 1;

        while (
                start < json.length()
                &&
                Character.isWhitespace(json.charAt(start))
        ) {

            start++;
        }

        if (start >= json.length()) {
            return null;
        }

        if (json.charAt(start) == '"') {

            start++;

            StringBuilder value =
                    new StringBuilder();

            boolean escaped = false;

            for (
                    int i = start;
                    i < json.length();
                    i++
            ) {

                char c =
                        json.charAt(i);

                if (escaped) {

                    value.append(c);
                    escaped = false;

                } else if (c == '\\') {

                    escaped = true;

                } else if (c == '"') {

                    break;

                } else {

                    value.append(c);
                }
            }

            return value.toString();
        }

        int end = start;

        while (
                end < json.length()
                &&
                json.charAt(end) != ','
                &&
                json.charAt(end) != '}'
                &&
                json.charAt(end) != ']'
        ) {

            end++;
        }

        return json.substring(start, end).trim();
    }


    // =========================================================
    // ESCAPE JSON
    // =========================================================

    private static String escapeJson(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }


    // =========================================================
    // CORS
    // =========================================================

    private static void addCorsHeaders(
            HttpExchange exchange
    ) {

        Headers headers =
                exchange.getResponseHeaders();

        headers.set(
                "Access-Control-Allow-Origin",
                "*"
        );

        headers.set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS"
        );

        headers.set(
                "Access-Control-Allow-Headers",
                "Content-Type"
        );

        headers.set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );
    }


    // =========================================================
    // SEND RESPONSE
    // =========================================================

    private static void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        byte[] bytes =
                response.getBytes(
                        StandardCharsets.UTF_8
                );

        exchange.sendResponseHeaders(
                statusCode,
                bytes.length
        );

        try (
                OutputStream output =
                        exchange.getResponseBody()
        ) {

            output.write(bytes);
        }
    }
}