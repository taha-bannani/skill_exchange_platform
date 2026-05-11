package com.skillexchange.dao;

import com.skillexchange.model.User;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public User create(User user) throws SQLException {
        String sql = "INSERT INTO users (email, pw_hash, username, full_name, bio, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getEmail()); stmt.setString(2, user.getPwHash()); stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getFullName()); stmt.setString(5, user.getBio()); stmt.setString(6, "user");
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) user.setId(rs.getInt(1));
            return user;
        }
    }
    
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'user' ORDER BY created_at DESC";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) users.add(mapResultSet(rs));
        }
        return users;
    }
    
    public User update(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, pw_hash = ?, username = ?, full_name = ?, bio = ?, is_active = ?, ban_count = ?, banned_until = ?, last_login = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getEmail()); stmt.setString(2, user.getPwHash()); stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getFullName()); stmt.setString(5, user.getBio()); stmt.setBoolean(6, user.isActive());
            stmt.setInt(7, user.getBanCount()); stmt.setTimestamp(8, user.getBannedUntil()); stmt.setTimestamp(9, user.getLastLogin());
            stmt.setInt(10, user.getId()); stmt.executeUpdate(); return user;
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void deactivate(int id, int durationDays) throws SQLException {
        String sql = "UPDATE users SET is_active = 0, ban_count = ban_count + 1, banned_until = DATEADD(day, ?, GETDATE()) WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, durationDays); stmt.setInt(2, id); stmt.executeUpdate(); }
    }
    
    public void activate(int id) throws SQLException {
        String sql = "UPDATE users SET is_active = 1, banned_until = NULL WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void updateLastLogin(int id) throws SQLException {
        String sql = "UPDATE users SET last_login = GETDATE() WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void updateAverageRating(int userId) throws SQLException {
        String sql = "UPDATE users SET average_rating = (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE reviewee_id = ?) WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, userId); stmt.setInt(2, userId); stmt.executeUpdate(); }
    }
    
    public List<User> search(String keyword) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'user' AND (username LIKE ? OR full_name LIKE ? OR email LIKE ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern); stmt.setString(2, pattern); stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) users.add(mapResultSet(rs));
        }
        return users;
    }
    
    private User mapResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id")); user.setEmail(rs.getString("email")); user.setPwHash(rs.getString("pw_hash"));
        user.setCreatedAt(rs.getTimestamp("created_at")); user.setLastLogin(rs.getTimestamp("last_login"));
        user.setUsername(rs.getString("username")); user.setFullName(rs.getString("full_name")); user.setBio(rs.getString("bio"));
        user.setActive(rs.getBoolean("is_active")); user.setBanCount(rs.getInt("ban_count")); user.setBannedUntil(rs.getTimestamp("banned_until"));
        user.setRole(rs.getString("role")); user.setTotalExchanges(rs.getInt("total_exchanges")); user.setAverageRating(rs.getDouble("average_rating"));
        return user;
    }
}