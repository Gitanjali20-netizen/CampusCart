import model.User;
import model.Buyer;
import model.Seller;
import model.Admin;
import model.Product;
import model.Book;
import model.Electronics;
import model.Stationery;
import model.HostelItem;
import model.CartItem;
import model.Cart;
import model.Order;
import model.OrderItem;
import model.Payment;
import model.UPIPayment;
import model.CardPayment;
import model.CashOnDelivery;
import model.Review;
import interfaces.Searchable;
import service.UserService;
import service.ProductService;
import service.CartService;
import service.OrderService;
import database.DBConnection;
import java.sql.Connection;
import dao.UserDAO;
import dao.ProductDAO;
import dao.OrderDAO;
import dao.ReviewDAO;
public class Main {

    public static void main(String[] args) {

        // User
        User user = new User(
            1,
            "Gitanjali",
            "student@college.com",
            "12345",
            "ST101",
            "My College"
        );

        System.out.println("===== USER DETAILS =====");
        user.displayUser();

        System.out.println();

        // Buyer
        Buyer buyer = new Buyer(
            2,
            "Rahul",
            "rahul@college.com",
            "12345",
            "ST102",
            "My College"
        );

        buyer.showDashboard();

        System.out.println();

        // Seller
        Seller seller = new Seller(
            3,
            "Priya",
            "priya@college.com",
            "12345",
            "ST103",
            "My College"
        );

        seller.showDashboard();

        System.out.println();

        // Admin
        
Admin admin = new Admin(
    4,
    "Admin",
    "admin@college.com",
    "admin123",
    "ADMIN01",
    "My College"
);

admin.showDashboard();

System.out.println();

// Product
Product product = new Product(
    101,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Rahul"
);

product.displayProduct();
System.out.println();

// Book
Book book = new Book(
    102,
    "DBMS Complete Book",
    300,
    "Used",
    "Priya",
    "Raghu Ramakrishnan",
    "Database Management Systems"
);

book.displayProduct();
System.out.println();

// Electronics
Electronics electronics = new Electronics(
    103,
    "Arduino UNO Starter Kit",
    750,
    "Like New",
    "Rahul",
    "Arduino",
    "6 Months"
);

electronics.displayProduct();
System.out.println();

// Stationery
Stationery stationery = new Stationery(
    104,
    "Engineering Drawing Set",
    250,
    "New",
    "Sneha",
    "Drawing Instruments",
    1
);

stationery.displayProduct();
System.out.println();

// Hostel Item
HostelItem hostelItem = new HostelItem(
    105,
    "College Backpack",
    600,
    "Like New",
    "Riya",
    "Backpack",
    "Medium"
);

hostelItem.displayProduct();
System.out.println();

// Cart Item
CartItem cartItem = new CartItem(
    product,
    2
);

cartItem.displayCartItem();
System.out.println();

// Cart
Cart cart = new Cart();

cart.addProduct(product, 2);

cart.displayCart();
System.out.println();

// Update quantity
cart.updateQuantity(101, 3);

cart.displayCart();

System.out.println();

// Remove product
cart.removeProduct(101);

cart.displayCart();
System.out.println();

// Create Order
Order order = new Order(
    5001,
    buyer
);

// Add products to order
order.addOrderItem(product, 2);

order.addOrderItem(book, 1);

// Display order
order.displayOrder();
System.out.println();

// Order Item
OrderItem orderItem = new OrderItem(
    product,
    2
);

orderItem.displayOrderItem();
System.out.println();

System.out.println("===== PAYMENT =====");

Payment payment1 = new UPIPayment(
    1800,
    "student@upi"
);

payment1.showAmount();
payment1.makePayment();

System.out.println();

Payment payment2 = new CardPayment(
    1800,
    "1234567812345678"
);

payment2.showAmount();
payment2.makePayment();

System.out.println();

Payment payment3 = new CashOnDelivery(
    1800
);

payment3.showAmount();
payment3.makePayment();
System.out.println();

Review review = new Review(
    1,
    buyer,
    product,
    5,
    "Very good product. Useful for college projects."
);

review.displayReview();
System.out.println();

System.out.println("===== PRODUCT SEARCH =====");

Searchable searchProduct = product;

System.out.println(
    "Search 'Arduino': "
    + searchProduct.search("Arduino")
);

System.out.println(
    "Search 'Books': "
    + searchProduct.search("Books")
);

System.out.println(
    "Search 'Laptop': "
    + searchProduct.search("Laptop")
);
System.out.println();

System.out.println("===== USER SERVICE =====");

UserService userService = new UserService();

User newUser = new User(
    10,
    "Amit",
    "amit@college.com",
    "12345",
    "ST110",
    "My College"
);

// Register user
userService.registerUser(newUser);

// Login user
User loggedInUser = userService.login(
    "amit@college.com",
    "12345"
);

if (loggedInUser != null) {

    System.out.println("Welcome, "
            + loggedInUser.getName());
}

// Display all users
userService.displayUsers();
System.out.println();

System.out.println("===== PRODUCT SERVICE =====");

ProductService productService = new ProductService();

// Add products
productService.addProduct(product);
productService.addProduct(book);
productService.addProduct(electronics);

// Display all products
productService.displayProducts();

// Search products
System.out.println();

productService.searchProducts("Arduino");

// Find product by ID
System.out.println();

Product foundProduct = productService.findProductById(101);

if (foundProduct != null) {

    System.out.println(
        "Product found: "
        + foundProduct.getProductName()
    );
}
System.out.println();

System.out.println("===== CART SERVICE =====");

CartService cartService = new CartService();

// Add products
cartService.addToCart(product, 2);
cartService.addToCart(book, 1);

// Display cart
cartService.displayCart();

// Show total
System.out.println(
    "Service Cart Total: ₹"
    + cartService.getCartTotal()
);
System.out.println();
System.out.println("===== DATABASE CONNECTION TEST =====");

Connection connection = DBConnection.getConnection();

if (connection != null) {
    System.out.println("CampusCart database connection successful!");
}
System.out.println();
System.out.println("===== USER DATABASE TEST =====");

UserDAO userDAO = new UserDAO();

User gitanjali = new User(
    0,
    "Gitanjali",
    "gitanjali@college.com",
    "12345",
    "ST101",
    "My College"
);

User sanskar = new User(
    0,
    "Sanskar",
    "sanskar@college.com",
    "12345",
    "ST102",
    "My College"
);

User mahi = new User(
    0,
    "Mahi",
    "mahi@college.com",
    "12345",
    "ST103",
    "My College"
);

User sarthak = new User(
    0,
    "Sarthak",
    "sarthak@college.com",
    "12345",
    "ST104",
    "My College"
);

userDAO.addUser(gitanjali);
userDAO.addUser(sanskar);
userDAO.addUser(mahi);
userDAO.addUser(sarthak);

userDAO.displayUsers();
System.out.println();
System.out.println("===== PRODUCT DATABASE TEST =====");

ProductDAO productDAO = new ProductDAO();

Product arduino = new Product(
    0,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

Product dbmsBook = new Product(
    0,
    "DBMS Complete Book",
    300,
    "Books",
    "Used",
    "Gitanjali"
);

Product drawingSet = new Product(
    0,
    "Engineering Drawing Set",
    250,
    "Stationery",
    "New",
    "Mahi"
);

Product backpack = new Product(
    0,
    "College Backpack",
    600,
    "Hostel Items",
    "Like New",
    "Sarthak"
);

productDAO.addProduct(arduino);
productDAO.addProduct(dbmsBook);
productDAO.addProduct(drawingSet);
productDAO.addProduct(backpack);

productDAO.displayProducts();
System.out.println();
System.out.println("===== ORDER DATABASE TEST =====");

OrderDAO orderDAO = new OrderDAO();

// Create buyer
User databaseBuyer = new User(
    1,
    "Gitanjali",
    "gitanjali@college.com",
    "12345",
    "ST101",
    "My College"
);

// Create products
Product orderProduct1 = new Product(
    101,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

Product orderProduct2 = new Product(
    102,
    "DBMS Complete Book",
    300,
    "Books",
    "Used",
    "Gitanjali"
);

// Create order
Order databaseOrder = new Order(0, databaseBuyer);

// Add products to order
databaseOrder.addOrderItem(orderProduct1, 1);
databaseOrder.addOrderItem(orderProduct2, 2);

// Display order
databaseOrder.displayOrder();

// Save order to database
orderDAO.addOrder(databaseOrder);

// Display all orders
orderDAO.displayOrders();
System.out.println();
System.out.println("===== REVIEW DATABASE TEST =====");

ReviewDAO reviewDAO = new ReviewDAO();

User reviewUser = new User(
    1,
    "Gitanjali",
    "gitanjali@college.com",
    "12345",
    "ST101",
    "My College"
);

Product reviewProduct = new Product(
    101,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

Review databaseReview = new Review(
    0,
    reviewUser,
    reviewProduct,
    5,
    "Very useful Arduino kit for college projects."
);

databaseReview.displayReview();

reviewDAO.addReview(databaseReview);

reviewDAO.displayReviews();
System.out.println();
System.out.println("===== PRODUCT UPDATE TEST =====");

ProductDAO crudProductDAO = new ProductDAO();

crudProductDAO.updateProductPrice(1, 800);

crudProductDAO.displayProducts();
System.out.println();
System.out.println("===== PRODUCT DELETE TEST =====");

ProductDAO deleteProductDAO = new ProductDAO();

deleteProductDAO.deleteProduct(4);

deleteProductDAO.displayProducts();
System.out.println();
System.out.println("===== USER DATABASE TEST =====");

userDAO = new UserDAO();

User databaseUser = new User(
        0,
        "Gitanjali",
        "gitanjali2@college.com",
        "12345",
        "ST201",
        "My College"
);

userDAO.addUser(databaseUser);

userDAO.displayUsers();
System.out.println();
System.out.println("===== USER UPDATE TEST =====");

userDAO.updateUserCollege(1, "Updated My College");

userDAO.displayUsers();
System.out.println();
System.out.println("===== USER DELETE TEST =====");

userDAO.deleteUser(37);

userDAO.displayUsers();
System.out.println();
System.out.println("===== ORDER UPDATE TEST =====");

orderDAO.updateOrderStatus(1, "Delivered");

orderDAO.displayOrders();
System.out.println();
System.out.println("===== ORDER DELETE TEST =====");

orderDAO.deleteOrder(10);

orderDAO.displayOrders();
System.out.println();
System.out.println("===== REVIEW UPDATE TEST =====");

reviewDAO.updateReview(
    11,
    4,
    "Good product, useful for college projects."
);

reviewDAO.displayReviews();
System.out.println();
System.out.println("===== REVIEW DELETE TEST =====");

reviewDAO.deleteReview(11);

reviewDAO.displayReviews();
System.out.println();
System.out.println("===== DATABASE LOGIN TEST =====");

UserService loginService = new UserService();
User databaseLoginUser = loginService.login(
    "gitanjali@college.com",
    "12345"
);

if (databaseLoginUser != null) {
    System.out.println("Welcome, " + databaseLoginUser.getName());
    System.out.println("Student ID: " + databaseLoginUser.getStudentId());
    System.out.println("College: " + databaseLoginUser.getCollegeName());
}
System.out.println();
System.out.println("===== PRODUCT SERVICE DATABASE TEST =====");

ProductService databaseProductService = new ProductService();

Product serviceProduct = new Product(
    0,
    "Java Programming Book",
    450,
    "Books",
    "Like New",
    "Mahi"
);

databaseProductService.addProduct(serviceProduct);
System.out.println();
System.out.println("===== ORDER SERVICE DATABASE TEST =====");

OrderService databaseOrderService = new OrderService();

User serviceBuyer = new User(
    1,
    "Gitanjali",
    "gitanjali@college.com",
    "12345",
    "ST101",
    "My College"
);

Product serviceOrderProduct = new Product(
    1,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

Order serviceOrder = new Order(0, serviceBuyer);

serviceOrder.addOrderItem(serviceOrderProduct, 1);

databaseOrderService.placeOrder(serviceOrder);
System.out.println();
System.out.println("===== CART SERVICE TEST =====");

CartService databaseCartService = new CartService();

Product cartProduct = new Product(
    1,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

databaseCartService.addToCart(cartProduct, 2);

databaseCartService.displayCart();

System.out.println("Cart Total: ₹"
        + databaseCartService.getCartTotal());
        System.out.println();
System.out.println("======================================");
System.out.println("   CAMPUSCART COMPLETE FLOW TEST");
System.out.println("======================================");

// 1. LOGIN
UserService finalUserService = new UserService();

User finalUser = finalUserService.login(
    "gitanjali@college.com",
    "12345"
);

if (finalUser == null) {
    System.out.println("Login failed.");
    return;
}

System.out.println("Logged in as: " + finalUser.getName());


// 2. PRODUCT
Product finalProduct = new Product(
    1,
    "Arduino UNO Starter Kit",
    750,
    "Electronics",
    "Like New",
    "Sanskar"
);

finalProduct.displayProduct();


// 3. CART
CartService finalCartService = new CartService();

finalCartService.addToCart(finalProduct, 1);

finalCartService.displayCart();


// 4. CREATE ORDER
OrderService finalOrderService = new OrderService();

Order finalOrder = new Order(
    0,
    finalUser
);

finalOrder.addOrderItem(
    finalProduct,
    1
);

System.out.println();
System.out.println("Placing order...");

finalOrderService.placeOrder(finalOrder);


// 5. DISPLAY ORDER
finalOrder.displayOrder();

System.out.println();
System.out.println("======================================");
System.out.println("   CAMPUSCART FLOW COMPLETED");
System.out.println("======================================");
System.out.println();
System.out.println("===== PAYMENT TEST =====");

Payment finalPayment = new UPIPayment(
    finalOrder.getTotalAmount(),
    "gitanjali@upi"
);

finalPayment.pay();
System.out.println();
System.out.println("===== ORDER STATUS FLOW TEST =====");

OrderDAO statusOrderDAO = new OrderDAO();

// Change order status to Confirmed
statusOrderDAO.updateOrderStatus(1, "Confirmed");

// Change order status to Delivered
statusOrderDAO.updateOrderStatus(1, "Delivered");

// Display final status
statusOrderDAO.displayOrders();

}
}