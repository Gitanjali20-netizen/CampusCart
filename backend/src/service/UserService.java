package service;

import java.util.ArrayList;

import model.User;
import dao.UserDAO;

public class UserService {

    private ArrayList<User> users;
    private UserDAO userDAO;

    public UserService() {
        users = new ArrayList<>();
        userDAO = new UserDAO();
    }

    // Register user in memory and database
    public void registerUser(User user) {

        users.add(user);

        userDAO.addUser(user);

        System.out.println("User registered successfully.");
    }

    // Login using database
    public User login(String email, String password) {

        User user = userDAO.findUser(email, password);

        if (user != null) {
            System.out.println("Login successful.");
            return user;
        }

        System.out.println("Invalid email or password.");
        return null;
    }

    public User findUserByEmail(String email) {

        for (User user : users) {

            if (user.getEmail().equals(email)) {
                return user;
            }
        }

        return null;
    }

    public void displayUsers() {

        System.out.println("===== REGISTERED USERS =====");

        for (User user : users) {

            user.displayUser();

            System.out.println("-------------------------");
        }
    }
}