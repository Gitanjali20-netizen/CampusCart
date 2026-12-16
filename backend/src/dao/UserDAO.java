package dao;

import database.DBConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // =====================================================
    // ADD USER / REGISTER
    // =====================================================

    public boolean addUser(User user) {

        String sql =
                "INSERT INTO users " +
                "(name, email, password, student_id, college_name) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getStudentId());
            statement.setString(5, user.getCollegeName());

            int rows =
                    statement.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "User added to database successfully."
                );

                return true;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to add user."
            );

            e.printStackTrace();
        }

        return false;
    }


    // =====================================================
    // CHECK EMAIL
    // =====================================================

    public boolean emailExists(String email) {

        String sql =
                "SELECT user_id FROM users " +
                "WHERE email = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            ResultSet result =
                    statement.executeQuery();

            return result.next();

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }


    // =====================================================
    // DISPLAY USERS
    // =====================================================

    public void displayUsers() {

        String sql =
                "SELECT * FROM users";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            ResultSet result =
                    statement.executeQuery()
        ) {

            System.out.println();
            System.out.println(
                    "===== USERS FROM DATABASE ====="
            );

            while (result.next()) {

                System.out.println(
                        "User ID: "
                        + result.getInt("user_id")
                );

                System.out.println(
                        "Name: "
                        + result.getString("name")
                );

                System.out.println(
                        "Email: "
                        + result.getString("email")
                );

                System.out.println(
                        "Student ID: "
                        + result.getString("student_id")
                );

                System.out.println(
                        "College: "
                        + result.getString("college_name")
                );

                System.out.println(
                        "-------------------------"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    // =====================================================
    // UPDATE USER COLLEGE
    // =====================================================

    public void updateUserCollege(
            int userId,
            String newCollege
    ) {

        String sql =
                "UPDATE users " +
                "SET college_name = ? " +
                "WHERE user_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, newCollege);
            statement.setInt(2, userId);

            int rows =
                    statement.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "User updated successfully."
                );

            } else {

                System.out.println(
                        "User not found."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    // =====================================================
    // DELETE USER
    // =====================================================

    public void deleteUser(int userId) {

        String sql =
                "DELETE FROM users " +
                "WHERE user_id = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            int rows =
                    statement.executeUpdate();

            if (rows > 0) {

                System.out.println(
                        "User deleted successfully."
                );

            } else {

                System.out.println(
                        "User not found."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    // =====================================================
    // LOGIN
    // =====================================================

    public User findUser(
            String email,
            String password
    ) {

        String sql =
                "SELECT * FROM users " +
                "WHERE email = ? " +
                "AND password = ?";

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);
            statement.setString(2, password);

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
}