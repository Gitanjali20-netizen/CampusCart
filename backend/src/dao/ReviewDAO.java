package dao;

import database.DBConnection;
import model.Review;
import model.ReviewRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // ==========================================
    // ADD REVIEW
    // Existing method compatibility
    // ==========================================

    public void addReview(Review review) {

        boolean success = saveReview(review);

        if (success) {
            System.out.println(
                    "Review added to database successfully."
            );
        } else {
            System.out.println(
                    "Failed to add review."
            );
        }
    }


    // ==========================================
    // SAVE REVIEW
    // Used by API
    // ==========================================

    public boolean saveReview(Review review) {

        if (review == null
                || review.getProduct() == null
                || review.getReviewer() == null) {

            System.out.println("Invalid review details.");
            return false;
        }

        if (review.getRating() < 1
                || review.getRating() > 5) {

            System.out.println("Rating must be between 1 and 5.");
            return false;
        }

        if (review.getComment() == null
                || review.getComment().trim().isEmpty()) {

            System.out.println("Review comment cannot be empty.");
            return false;
        }

        String sql =
                "INSERT INTO reviews " +
                "(product_id, user_id, rating, comment) " +
                "VALUES (?, ?, ?, ?)";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    review.getProduct().getProductId()
            );

            statement.setInt(
                    2,
                    review.getReviewer().getUserId()
            );

            statement.setInt(
                    3,
                    review.getRating()
            );

            statement.setString(
                    4,
                    review.getComment().trim()
            );

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {

            System.out.println("Error saving review:");
            e.printStackTrace();

            return false;
        }
    }


    // ==========================================
    // DISPLAY ALL REVIEWS
    // ==========================================

    public void displayReviews() {

        String sql = "SELECT * FROM reviews";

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
                    "===== REVIEWS FROM DATABASE ====="
            );

            while (result.next()) {

                System.out.println(
                        "Review ID: "
                        + result.getInt("review_id")
                );

                System.out.println(
                        "Product ID: "
                        + result.getInt("product_id")
                );

                System.out.println(
                        "User ID: "
                        + result.getInt("user_id")
                );

                System.out.println(
                        "Rating: "
                        + result.getInt("rating")
                        + "/5"
                );

                System.out.println(
                        "Comment: "
                        + result.getString("comment")
                );

                System.out.println(
                        "-------------------------"
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // UPDATE REVIEW
    // ==========================================

    public void updateReview(
            int reviewId,
            int newRating,
            String newComment
    ) {

        if (newRating < 1 || newRating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return;
        }

        if (newComment == null || newComment.trim().isEmpty()) {
            System.out.println("Comment cannot be empty.");
            return;
        }

        String sql =
                "UPDATE reviews " +
                "SET rating = ?, comment = ? " +
                "WHERE review_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, newRating);
            statement.setString(2, newComment.trim());
            statement.setInt(3, reviewId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Review updated successfully.");
            } else {
                System.out.println("Review not found.");
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // DELETE REVIEW
    // ==========================================

    public void deleteReview(int reviewId) {

        String sql =
                "DELETE FROM reviews WHERE review_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, reviewId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Review deleted successfully.");
            } else {
                System.out.println("Review not found.");
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }


    // ==========================================
    // GET REVIEWS BY PRODUCT ID
    // ==========================================

    public List<ReviewRecord> getReviewsByProductId(
            int productId
    ) {

        List<ReviewRecord> reviews = new ArrayList<>();

        String sql =
                "SELECT " +
                "r.review_id, " +
                "r.product_id, " +
                "r.user_id, " +
                "r.rating, " +
                "r.comment, " +
                "u.name AS user_name " +
                "FROM reviews r " +
                "LEFT JOIN users u " +
                "ON r.user_id = u.user_id " +
                "WHERE r.product_id = ? " +
                "ORDER BY r.review_id DESC";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    ReviewRecord review = new ReviewRecord(
                            result.getInt("review_id"),
                            result.getInt("product_id"),
                            result.getInt("user_id"),
                            result.getInt("rating"),
                            result.getString("comment"),
                            result.getString("user_name")
                    );

                    reviews.add(review);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return reviews;
    }


    // ==========================================
    // GET AVERAGE RATING
    // ==========================================

    public double getAverageRating(int productId) {

        String sql =
                "SELECT AVG(rating) AS average_rating " +
                "FROM reviews " +
                "WHERE product_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getDouble("average_rating");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0.0;
    }


    // ==========================================
    // GET REVIEW COUNT
    // ==========================================

    public int getReviewCount(int productId) {

        String sql =
                "SELECT COUNT(*) AS review_count " +
                "FROM reviews " +
                "WHERE product_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, productId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("review_count");
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }
}