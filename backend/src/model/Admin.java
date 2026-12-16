package model;

public class Admin extends User {

    public Admin(int userId, String name, String email,
                 String password, String studentId,
                 String collegeName) {

        super(userId, name, email, password, studentId, collegeName);
    }

    public void showDashboard() {
        System.out.println("===== ADMIN DASHBOARD =====");
        System.out.println("Welcome, " + getName());
        System.out.println("You can manage users and products.");
    }
}
