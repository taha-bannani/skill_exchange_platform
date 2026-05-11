package com.skillexchange.dao;

import com.skillexchange.model.Exchange;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Exchange create(Exchange exchange) throws SQLException {
        String sql = "INSERT INTO exchanges (requester_id, receiver_id, skill_offered_id, skill_requested_id, course_offered_id, course_requested_id, status, matching_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, exchange.getRequesterId()); stmt.setInt(2, exchange.getReceiverId()); stmt.setInt(3, exchange.getSkillOfferedId());
            stmt.setInt(4, exchange.getSkillRequestedId());
            if (exchange.getCourseOfferedId() != null) stmt.setInt(5, exchange.getCourseOfferedId()); else stmt.setNull(5, Types.INTEGER);
            if (exchange.getCourseRequestedId() != null) stmt.setInt(6, exchange.getCourseRequestedId()); else stmt.setNull(6, Types.INTEGER);
            stmt.setString(7, exchange.getStatus()); stmt.setString(8, exchange.getMatchingType());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) exchange.setId(rs.getInt(1));
            return exchange;
        }
    }
    
    public Exchange findById(int id) throws SQLException {
        String sql = "SELECT e.*, u1.username as requester_username, u2.username as receiver_username, s1.name as skill_offered_name, s2.name as skill_requested_name, c1.title as course_offered_title, c2.title as course_requested_title FROM exchanges e JOIN users u1 ON e.requester_id = u1.id JOIN users u2 ON e.receiver_id = u2.id JOIN skills s1 ON e.skill_offered_id = s1.id JOIN skills s2 ON e.skill_requested_id = s2.id LEFT JOIN courses c1 ON e.course_offered_id = c1.id LEFT JOIN courses c2 ON e.course_requested_id = c2.id WHERE e.id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<Exchange> findAll() throws SQLException {
        List<Exchange> exchanges = new ArrayList<>();
        String sql = "SELECT e.*, u1.username as requester_username, u2.username as receiver_username, s1.name as skill_offered_name, s2.name as skill_requested_name, c1.title as course_offered_title, c2.title as course_requested_title FROM exchanges e JOIN users u1 ON e.requester_id = u1.id JOIN users u2 ON e.receiver_id = u2.id JOIN skills s1 ON e.skill_offered_id = s1.id JOIN skills s2 ON e.skill_requested_id = s2.id LEFT JOIN courses c1 ON e.course_offered_id = c1.id LEFT JOIN courses c2 ON e.course_requested_id = c2.id ORDER BY e.created_at DESC";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) exchanges.add(mapResultSet(rs));
        }
        return exchanges;
    }
    
    public List<Exchange> findByUser(int userId) throws SQLException {
        List<Exchange> exchanges = new ArrayList<>();
        String sql = "SELECT e.*, u1.username as requester_username, u2.username as receiver_username, s1.name as skill_offered_name, s2.name as skill_requested_name, c1.title as course_offered_title, c2.title as course_requested_title FROM exchanges e JOIN users u1 ON e.requester_id = u1.id JOIN users u2 ON e.receiver_id = u2.id JOIN skills s1 ON e.skill_offered_id = s1.id JOIN skills s2 ON e.skill_requested_id = s2.id LEFT JOIN courses c1 ON e.course_offered_id = c1.id LEFT JOIN courses c2 ON e.course_requested_id = c2.id WHERE e.requester_id = ? OR e.receiver_id = ? ORDER BY e.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); stmt.setInt(2, userId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) exchanges.add(mapResultSet(rs));
        }
        return exchanges;
    }
    
    public List<Exchange> findByStatus(String status) throws SQLException {
        List<Exchange> exchanges = new ArrayList<>();
        String sql = "SELECT e.*, u1.username as requester_username, u2.username as receiver_username, s1.name as skill_offered_name, s2.name as skill_requested_name, c1.title as course_offered_title, c2.title as course_requested_title FROM exchanges e JOIN users u1 ON e.requester_id = u1.id JOIN users u2 ON e.receiver_id = u2.id JOIN skills s1 ON e.skill_offered_id = s1.id JOIN skills s2 ON e.skill_requested_id = s2.id LEFT JOIN courses c1 ON e.course_offered_id = c1.id LEFT JOIN courses c2 ON e.course_requested_id = c2.id WHERE e.status = ? ORDER BY e.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status); ResultSet rs = stmt.executeQuery();
            while (rs.next()) exchanges.add(mapResultSet(rs));
        }
        return exchanges;
    }
    
    public void updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE exchanges SET status = ?, updated_at = GETDATE()" + (status.equals("completed") ? ", completed_at = GETDATE()" : "") + " WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setString(1, status); stmt.setInt(2, id); stmt.executeUpdate(); }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM exchanges WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public List<Integer> findMatchingUsers(int userId, int skillRequestedId, int skillOfferedId) throws SQLException {
        List<Integer> userIds = new ArrayList<>();
        String sql = "SELECT DISTINCT u.id FROM users u JOIN courses c ON u.id = c.user_id WHERE u.id != ? AND u.is_active = 1 AND c.skill_id = ? AND c.is_active = 1 AND EXISTS (SELECT 1 FROM courses c2 WHERE c2.user_id = u.id AND c2.skill_id = ? AND c2.is_active = 1)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); stmt.setInt(2, skillOfferedId); stmt.setInt(3, skillRequestedId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) userIds.add(rs.getInt("id"));
        }
        return userIds;
    }
    
    private Exchange mapResultSet(ResultSet rs) throws SQLException {
        Exchange exchange = new Exchange();
        exchange.setId(rs.getInt("id")); exchange.setRequesterId(rs.getInt("requester_id")); exchange.setReceiverId(rs.getInt("receiver_id"));
        exchange.setSkillOfferedId(rs.getInt("skill_offered_id")); exchange.setSkillRequestedId(rs.getInt("skill_requested_id"));
        exchange.setCourseOfferedId(rs.getObject("course_offered_id") != null ? rs.getInt("course_offered_id") : null);
        exchange.setCourseRequestedId(rs.getObject("course_requested_id") != null ? rs.getInt("course_requested_id") : null);
        exchange.setStatus(rs.getString("status")); exchange.setMatchingType(rs.getString("matching_type"));
        exchange.setCreatedAt(rs.getTimestamp("created_at")); exchange.setUpdatedAt(rs.getTimestamp("updated_at")); exchange.setCompletedAt(rs.getTimestamp("completed_at"));
        exchange.setRequesterUsername(rs.getString("requester_username")); exchange.setReceiverUsername(rs.getString("receiver_username"));
        exchange.setSkillOfferedName(rs.getString("skill_offered_name")); exchange.setSkillRequestedName(rs.getString("skill_requested_name"));
        exchange.setCourseOfferedTitle(rs.getString("course_offered_title")); exchange.setCourseRequestedTitle(rs.getString("course_requested_title"));
        return exchange;
    }
}