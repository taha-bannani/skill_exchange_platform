package com.skillexchange.model;

import java.sql.Timestamp;

public class Admin {
    private int id;
    private String email;
    private String pwHash;
    private Timestamp createdAt;
    private Timestamp lastLogin;
    private String role;
    
    public Admin() {}
    
    public Admin(int id, String email, String pwHash, Timestamp createdAt, Timestamp lastLogin) {
        this.id = id; this.email = email; this.pwHash = pwHash; this.createdAt = createdAt; this.lastLogin = lastLogin; this.role = "admin";
    }
    
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getPwHash() { return pwHash; } public void setPwHash(String pwHash) { this.pwHash = pwHash; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getLastLogin() { return lastLogin; } public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }
    public String getRole() { return role; } public void setRole(String role) { this.role = role; }
}