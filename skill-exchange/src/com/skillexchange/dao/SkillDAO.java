package com.skillexchange.dao;

import com.skillexchange.model.Skill;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SkillDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Skill create(Skill skill) throws SQLException {
        String sql = "INSERT INTO skills (name, category, description) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, skill.getName()); stmt.setString(2, skill.getCategory()); stmt.setString(3, skill.getDescription());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) skill.setId(rs.getInt(1));
            return skill;
        }
    }
    
    public Skill findById(int id) throws SQLException {
        String sql = "SELECT * FROM skills WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<Skill> findAll() throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT * FROM skills ORDER BY name";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) skills.add(mapResultSet(rs));
        }
        return skills;
    }
    
    public Skill update(Skill skill) throws SQLException {
        String sql = "UPDATE skills SET name = ?, category = ?, description = ?, offer_count = ?, request_count = ?, trending_score = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, skill.getName()); stmt.setString(2, skill.getCategory()); stmt.setString(3, skill.getDescription());
            stmt.setInt(4, skill.getOfferCount()); stmt.setInt(5, skill.getRequestCount()); stmt.setDouble(6, skill.getTrendingScore());
            stmt.setInt(7, skill.getId()); stmt.executeUpdate(); return skill;
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM skills WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public List<Skill> search(String keyword) throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT * FROM skills WHERE name LIKE ? OR category LIKE ? OR description LIKE ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern); stmt.setString(2, pattern); stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) skills.add(mapResultSet(rs));
        }
        return skills;
    }
    
    public List<Skill> filterByCategory(String category) throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT * FROM skills WHERE category = ? ORDER BY name";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category); ResultSet rs = stmt.executeQuery();
            while (rs.next()) skills.add(mapResultSet(rs));
        }
        return skills;
    }
    
    public List<Skill> getTrendingSkills(int limit) throws SQLException {
        List<Skill> skills = new ArrayList<>();
        String sql = "SELECT TOP (?) * FROM skills ORDER BY trending_score DESC, offer_count DESC, request_count DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit); ResultSet rs = stmt.executeQuery();
            while (rs.next()) skills.add(mapResultSet(rs));
        }
        return skills;
    }
    
    public void incrementOfferCount(int skillId) throws SQLException {
        String sql = "UPDATE skills SET offer_count = offer_count + 1 WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, skillId); stmt.executeUpdate(); }
    }
    
    public void incrementRequestCount(int skillId) throws SQLException {
        String sql = "UPDATE skills SET request_count = request_count + 1 WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, skillId); stmt.executeUpdate(); }
    }
    
    public void updateTrendingScores() throws SQLException {
        String sql = "UPDATE skills SET trending_score = (offer_count * 1.0 + request_count * 1.5) / CASE WHEN DATEDIFF(day, created_at, GETDATE()) = 0 THEN 1 ELSE DATEDIFF(day, created_at, GETDATE()) END";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement()) { stmt.executeUpdate(sql); }
    }
    
    public List<String> getAllCategories() throws SQLException {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM skills ORDER BY category";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) categories.add(rs.getString("category"));
        }
        return categories;
    }
    
    private Skill mapResultSet(ResultSet rs) throws SQLException {
        return new Skill(rs.getInt("id"), rs.getString("name"), rs.getString("category"), rs.getString("description"),
            rs.getInt("offer_count"), rs.getInt("request_count"), rs.getDouble("trending_score"), rs.getTimestamp("created_at"));
    }
}