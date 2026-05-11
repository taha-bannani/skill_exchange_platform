package com.skillexchange.dao;

import com.skillexchange.model.Course;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Course create(Course course) throws SQLException {
        String sql = "INSERT INTO courses (user_id, skill_id, title, description, level, file_path, file_name, file_type) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, course.getUserId()); stmt.setInt(2, course.getSkillId()); stmt.setString(3, course.getTitle());
            stmt.setString(4, course.getDescription()); stmt.setString(5, course.getLevel()); stmt.setString(6, course.getFilePath());
            stmt.setString(7, course.getFileName()); stmt.setString(8, course.getFileType());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) course.setId(rs.getInt(1));
            return course;
        }
    }
    
    public Course findById(int id) throws SQLException {
        String sql = "SELECT c.*, u.username, s.name as skill_name, (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE course_id = c.id) as avg_rating FROM courses c JOIN users u ON c.user_id = u.id JOIN skills s ON c.skill_id = s.id WHERE c.id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<Course> findAll() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.username, s.name as skill_name, (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE course_id = c.id) as avg_rating FROM courses c JOIN users u ON c.user_id = u.id JOIN skills s ON c.skill_id = s.id WHERE c.is_active = 1 ORDER BY c.created_at DESC";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) courses.add(mapResultSet(rs));
        }
        return courses;
    }
    
    public List<Course> findByUser(int userId) throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.username, s.name as skill_name, (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE course_id = c.id) as avg_rating FROM courses c JOIN users u ON c.user_id = u.id JOIN skills s ON c.skill_id = s.id WHERE c.user_id = ? AND c.is_active = 1 ORDER BY c.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) courses.add(mapResultSet(rs));
        }
        return courses;
    }
    
    public List<Course> findBySkill(int skillId) throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.username, s.name as skill_name, (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE course_id = c.id) as avg_rating FROM courses c JOIN users u ON c.user_id = u.id JOIN skills s ON c.skill_id = s.id WHERE c.skill_id = ? AND c.is_active = 1 ORDER BY c.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, skillId); ResultSet rs = stmt.executeQuery();
            while (rs.next()) courses.add(mapResultSet(rs));
        }
        return courses;
    }
    
    public Course update(Course course) throws SQLException {
        String sql = "UPDATE courses SET title = ?, description = ?, level = ?, file_path = ?, file_name = ?, file_type = ?, is_active = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, course.getTitle()); stmt.setString(2, course.getDescription()); stmt.setString(3, course.getLevel());
            stmt.setString(4, course.getFilePath()); stmt.setString(5, course.getFileName()); stmt.setString(6, course.getFileType());
            stmt.setBoolean(7, course.isActive()); stmt.setInt(8, course.getId()); stmt.executeUpdate(); return course;
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "UPDATE courses SET is_active = 0 WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void hardDelete(int id) throws SQLException {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public List<Course> search(String keyword) throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.username, s.name as skill_name, (SELECT AVG(CAST(rating AS DECIMAL(3,2))) FROM reviews WHERE course_id = c.id) as avg_rating FROM courses c JOIN users u ON c.user_id = u.id JOIN skills s ON c.skill_id = s.id WHERE c.is_active = 1 AND (c.title LIKE ? OR c.description LIKE ? OR s.name LIKE ?) ORDER BY c.created_at DESC";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern); stmt.setString(2, pattern); stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) courses.add(mapResultSet(rs));
        }
        return courses;
    }
    
    private Course mapResultSet(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getInt("id")); course.setUserId(rs.getInt("user_id")); course.setSkillId(rs.getInt("skill_id"));
        course.setTitle(rs.getString("title")); course.setDescription(rs.getString("description")); course.setLevel(rs.getString("level"));
        course.setFilePath(rs.getString("file_path")); course.setFileName(rs.getString("file_name")); course.setFileType(rs.getString("file_type"));
        course.setCreatedAt(rs.getTimestamp("created_at")); course.setActive(rs.getBoolean("is_active"));
        course.setUsername(rs.getString("username")); course.setSkillName(rs.getString("skill_name")); course.setAverageRating(rs.getDouble("avg_rating"));
        return course;
    }
}