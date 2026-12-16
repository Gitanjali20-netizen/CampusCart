package model;

public class Review {

    private int reviewId;

    private User reviewer;

    private Product product;

    private int rating;

    private String comment;


    // ==========================================
    // CONSTRUCTOR 1
    // Used for normal review with Buyer
    // ==========================================

    public Review(
            int reviewId,
            Buyer reviewer,
            Product product,
            int rating,
            String comment
    ) {

        this.reviewId = reviewId;
        this.reviewer = reviewer;
        this.product = product;
        this.rating = rating;
        this.comment = comment;
    }


    // ==========================================
    // CONSTRUCTOR 2
    // Used for review with User
    // ==========================================

    public Review(
            int reviewId,
            User reviewer,
            Product product,
            int rating,
            String comment
    ) {

        this.reviewId = reviewId;
        this.reviewer = reviewer;
        this.product = product;
        this.rating = rating;
        this.comment = comment;
    }


    // ==========================================
    // CONSTRUCTOR 3
    // Used by existing Main.java
    // ==========================================

    public Review(
            int reviewId,
            User reviewer,
            Product product,
            String comment
    ) {

        this.reviewId = reviewId;
        this.reviewer = reviewer;
        this.product = product;
        this.comment = comment;
        this.rating = 0;
    }


    // ==========================================
    // GETTERS
    // ==========================================

    public int getReviewId() {

        return reviewId;
    }


    public User getReviewer() {

        return reviewer;
    }


    public Product getProduct() {

        return product;
    }


    public int getRating() {

        return rating;
    }


    public String getComment() {

        return comment;
    }


    // ==========================================
    // SETTERS
    // ==========================================

    public void setReviewId(int reviewId) {

        this.reviewId = reviewId;
    }


    public void setReviewer(User reviewer) {

        this.reviewer = reviewer;
    }


    public void setProduct(Product product) {

        this.product = product;
    }


    public void setRating(int rating) {

        this.rating = rating;
    }


    public void setComment(String comment) {

        this.comment = comment;
    }


    // ==========================================
    // DISPLAY REVIEW
    // ==========================================

    public void displayReview() {

        System.out.println(
                "===== REVIEW DETAILS ====="
        );

        System.out.println(
                "Review ID: " + reviewId
        );

        if (reviewer != null) {

            System.out.println(
                    "Reviewer: "
                    + reviewer.getName()
            );
        }

        if (product != null) {

            System.out.println(
                    "Product: "
                    + product.getProductName()
            );
        }

        System.out.println(
                "Rating: "
                + rating
                + "/5"
        );

        System.out.println(
                "Comment: "
                + comment
        );

        System.out.println(
                "-------------------------"
        );
    }
}