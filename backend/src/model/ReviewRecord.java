package model;

public class ReviewRecord {

    private int reviewId;
    private int productId;
    private int userId;
    private int rating;
    private String comment;
    private String userName;

    public ReviewRecord(
            int reviewId,
            int productId,
            int userId,
            int rating,
            String comment,
            String userName
    ) {
        this.reviewId = reviewId;
        this.productId = productId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.userName = userName;
    }

    public int getReviewId() {
        return reviewId;
    }

    public int getProductId() {
        return productId;
    }

    public int getUserId() {
        return userId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getUserName() {
        return userName;
    }
}
