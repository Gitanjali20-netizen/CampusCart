package model;

public class Seller extends User {

    public Seller(int userId, String name, String email,
                  String password, String studentId,
                  String collegeName) {

        super(userId, name, email, password,
              studentId, collegeName);
    }

    public void showDashboard() {
        System.out.println("===== SELLER DASHBOARD =====");
        System.out.println("Welcome, " + getName());
        System.out.println("You can list and manage products.");
    }
}
