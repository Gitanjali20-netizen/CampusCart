package model;

public class Buyer extends User {

    public Buyer(int userId, String name, String email,
                 String password, String studentId,
                 String collegeName) {

        super(userId, name, email, password,
              studentId, collegeName);
    }

    public void showDashboard() {
        System.out.println("===== BUYER DASHBOARD =====");
        System.out.println("Welcome, " + getName());
        System.out.println("You can browse and purchase products.");
    }
}
