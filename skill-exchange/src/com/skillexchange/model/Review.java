package com.skillexchange.model;

import java.sql.Timestamp;

public class Review {
    private int id; private int courseId; private int reviewerId; private int revieweeId; private int exchangeId;
    private int rating; private String comment; private Timestamp createdAt;
    private String reviewerUsername; private String revieweeUsername; private String courseTitle;
    
    public Review() {}
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getCourseId() { return courseId; } public void setCourseId(int courseId) { this.courseId = courseId; }
    public int getReviewerId() { return reviewerId; } public void setReviewerId(int reviewerId) { this.reviewerId = reviewerId; }
    public int getRevieweeId() { return revieweeId; } public void setRevieweeId(int revieweeId) { this.revieweeId = revieweeId; }
    public int getExchangeId() { return exchangeId; } public void setExchangeId(int exchangeId) { this.exchangeId = exchangeId; }
    public int getRating() { return rating; } public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; } public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getReviewerUsername() { return reviewerUsername; } public void setReviewerUsername(String reviewerUsername) { this.reviewerUsername = reviewerUsername; }
    public String getRevieweeUsername() { return revieweeUsername; } public void setRevieweeUsername(String revieweeUsername) { this.revieweeUsername = revieweeUsername; }
    public String getCourseTitle() { return courseTitle; } public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
}