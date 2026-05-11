package com.skillexchange.dao;

import com.skillexchange.model.Notification;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Notification create(Notification notification) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, title, message, type) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, notification.getUserId()); stmt.setString(2, notification.getTitle()); stmt.setString(3, notification.getMessage()); stmt.setString(4, notification.getType());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) notification.setId(rs.getInt(1));
            return notification;
        }
    }
    
    public List<Notification> findByUser(int userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) notifications.add(mapResultSet(rs));
        }
        return notifications;
    }
    
    public List<Notification> findUnreadByUser(int userId) throws SQLException {
        List<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND is_read = 0 ORDER BY created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) notifications.add(mapResultSet(rs));
        }
        return notifications;
    }
    
    public void markAsRead(int id) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void markAllAsRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, userId); stmt.executeUpdate(); }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM notifications WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    private Notification mapResultSet(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getInt("id")); notification.setUserId(rs.getInt("user_id")); notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message")); notification.setType(rs.getString("type")); notification.setRead(rs.getBoolean("is_read"));
        notification.setCreatedAt(rs.getTimestamp("created_at"));
        return notification;
    }
}