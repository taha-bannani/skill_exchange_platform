package com.skillexchange.dao;

import com.skillexchange.model.AuthToken;
import com.skillexchange.util.DatabaseConnection;
import java.sql.*;

public class AuthTokenDAO {
    private DatabaseConnection db = DatabaseConnection.getInstance();
    
    public AuthToken create(AuthToken token) throws SQLException {
        String sql = "INSERT INTO auth_tokens (user_id, token, user_type, expires_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, token.getUserId());
            stmt.setString(2, token.getToken());
            stmt.setString(3, token.getUserType());
            stmt.setTimestamp(4, token.getExpiresAt());
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                token.setId(rs.getInt(1));
            }
            return token;
        }
    }
    
    public AuthToken findByToken(String token) throws SQLException {
        String sql = "SELECT * FROM auth_tokens WHERE token = ? AND expires_at > GETDATE()";
        try (Connection conn = db.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
            return null;
        }
    }
    
    public void deleteByToken(String token) throws SQLException {
        String sql = "DELETE FROM auth_tokens WHERE token = ?";
        try (Connection conn = db.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, token);
            stmt.executeUpdate();
        }
    }
    
    public void deleteExpired() throws SQLException {
        String sql = "DELETE FROM auth_tokens WHERE expires_at <= GETDATE()";
        try (Connection conn = db.getConnection(); 
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
    
    private AuthToken mapResultSet(ResultSet rs) throws SQLException {
        AuthToken token = new AuthToken();
        token.setId(rs.getInt("id"));
        token.setUserId(rs.getInt("user_id"));
        token.setToken(rs.getString("token"));
        token.setUserType(rs.getString("user_type"));
        token.setExpiresAt(rs.getTimestamp("expires_at"));
        token.setCreatedAt(rs.getTimestamp("created_at"));
        return token;
    }
}