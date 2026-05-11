package com.skillexchange.dao;

import com.skillexchange.model.Admin;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public Admin create(Admin admin) throws SQLException {
        String sql = "INSERT INTO admins (email, pw_hash, role) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, admin.getEmail()); stmt.setString(2, admin.getPwHash()); stmt.setString(3, admin.getRole());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) admin.setId(rs.getInt(1));
            return admin;
        }
    }
    
    public Admin findById(int id) throws SQLException {
        String sql = "SELECT * FROM admins WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public Admin findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM admins WHERE email = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email); ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs); return null;
        }
    }
    
    public List<Admin> findAll() throws SQLException {
        List<Admin> admins = new ArrayList<>();
        String sql = "SELECT * FROM admins ORDER BY created_at DESC";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) admins.add(mapResultSet(rs));
        }
        return admins;
    }
    
    public Admin update(Admin admin) throws SQLException {
        String sql = "UPDATE admins SET email = ?, pw_hash = ?, last_login = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, admin.getEmail()); stmt.setString(2, admin.getPwHash()); stmt.setTimestamp(3, admin.getLastLogin()); stmt.setInt(4, admin.getId());
            stmt.executeUpdate(); return admin;
        }
    }
    
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM admins WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    public void updateLastLogin(int id) throws SQLException {
        String sql = "UPDATE admins SET last_login = GETDATE() WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) { stmt.setInt(1, id); stmt.executeUpdate(); }
    }
    
    private Admin mapResultSet(ResultSet rs) throws SQLException {
        return new Admin(rs.getInt("id"), rs.getString("email"), rs.getString("pw_hash"), rs.getTimestamp("created_at"), rs.getTimestamp("last_login"));
    }
}