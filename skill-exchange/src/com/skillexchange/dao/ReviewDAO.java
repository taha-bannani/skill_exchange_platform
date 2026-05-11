package com.skillexchange.dao;

import com.skillexchange.model.Review;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Review create(Review review) throws SQLException {
        String sql = "INSERT INTO reviews (course_id, reviewer_id, reviewee_id, exchange_id, rating, comment) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, review.getCourseId()); stmt.setInt(2, review.getReviewerId()); stmt.setInt(3, review.getRevieweeId());
            stmt.setInt(4, review.getExchangeId()); stmt.setInt(5, review.getRating()); stmt.setString(6, review.getComment());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) review.setId(rs.getInt(1));
            return review;
        }
    }
    
    public Review findById(int id) throws SQLException {
        String sql = "SELECT r.*, u1.username as reviewer_username, u2.username as reviewee_username, c.title as course_title FROM reviews r JOIN users u1 ON r.reviewer_id = u1.id JOIN users u2 ON r.reviewee_id = u2.id JOIN courses c ON r.course_id = c.id WHERE r.id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<Review> findAll() throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u1.username as reviewer_username, u2.username as reviewee_username, c.title as course_title FROM reviews r JOIN users u1 ON r.reviewer_id = u1.id JOIN users u2 ON r.reviewee_id = u2.id JOIN courses c ON r.course_id = c.id ORDER BY r.created_at DESC";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) reviews.add(mapResultSet(rs));
        }
        return reviews;
    }
    
    public List<Review> findByCourse(int courseId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u1.username as reviewer_username, u2.username as reviewee_username, c.title as course_title FROM reviews r JOIN users u1 ON r.reviewer_id = u1.id JOIN users u2 ON r.reviewee_id = u2.id JOIN courses c ON r.course_id = c.id WHERE r.course_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) reviews.add(mapResultSet(rs));
        }
        return reviews;
    }
    
    public List<Review> findByReviewee(int revieweeId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        String sql = "SELECT r.*, u1.username as reviewer_username, u2.username as reviewee_username, c.title as course_title FROM reviews r JOIN users u1 ON r.reviewer_id = u1.id JOIN users u2 ON r.reviewee_id = u2.id JOIN courses c ON r.course_id = c.id WHERE r.reviewee_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, revieweeId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) reviews.add(mapResultSet(rs));
        }
        return reviews;
    }
    
    public Review update(Review review) throws SQLException {
        String sql = "UPDATE reviews SET rating = ?, comment = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, review.getRating()); stmt.setString(2, review.getComment()); stmt.setInt(3, review.getId()); stmt.executeUpdate(); return review;
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public double getAverageRatingForUser(int userId) throws SQLException {
        String sql = "SELECT AVG(CAST(rating AS DECIMAL(3,2))) as avg_rating FROM reviews WHERE reviewee_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble("avg_rating"); return 0.0;
        }
    }
    
    public boolean canReview(int userId, int courseId, int exchangeId) throws SQLException {
        String sql = "SELECT dbo.fn_CanReviewCourse(?, ?, ?) as can_review";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); stmt.setInt(2, courseId); stmt.setInt(3, exchangeId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBoolean("can_review"); return false;
        }
    }
    
    private Review mapResultSet(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setId(rs.getInt("id")); review.setCourseId(rs.getInt("course_id")); review.setReviewerId(rs.getInt("reviewer_id"));
        review.setRevieweeId(rs.getInt("reviewee_id")); review.setExchangeId(rs.getInt("exchange_id")); review.setRating(rs.getInt("rating"));
        review.setComment(rs.getString("comment")); review.setCreatedAt(rs.getTimestamp("created_at"));
        review.setReviewerUsername(rs.getString("reviewer_username")); review.setRevieweeUsername(rs.getString("reviewee_username")); review.setCourseTitle(rs.getString("course_title"));
        return review;
    }
}