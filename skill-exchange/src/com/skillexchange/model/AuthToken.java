package com.skillexchange.model;

import java.sql.Timestamp;

public class AuthToken {
    private int id; private int userId; private String token; private String userType; private Timestamp expiresAt; private Timestamp createdAt;
    
    public AuthToken() {}
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; } public void setUserId(int userId) { this.userId = userId; }
    public String getToken() { return token; } public void setToken(String token) { this.token = token; }
    public String getUserType() { return userType; } public void setUserType(String userType) { this.userType = userType; }
    public Timestamp getExpiresAt() { return expiresAt; } public void setExpiresAt(Timestamp expiresAt) { this.expiresAt = expiresAt; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}