package com.skillexchange.model;

import java.sql.Timestamp;

public class User extends Admin {
    private String username;
    private String fullName;
    private String bio;
    private boolean isActive;
    private int banCount;
    private Timestamp bannedUntil;
    private int totalExchanges;
    private double averageRating;
    
    public User() { super(); setRole("user"); }
    
    public User(int id, String email, String pwHash, Timestamp createdAt, Timestamp lastLogin,
                String username, String fullName, String bio, boolean isActive, int banCount) {
        super(id, email, pwHash, createdAt, lastLogin);
        this.username = username; this.fullName = fullName; this.bio = bio; this.isActive = isActive; this.banCount = banCount; setRole("user");
    }
    
    public String getUsername() { return username; } public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
    public String getBio() { return bio; } public void setBio(String bio) { this.bio = bio; }
    public boolean isActive() { return isActive; } public void setActive(boolean active) { isActive = active; }
    public int getBanCount() { return banCount; } public void setBanCount(int banCount) { this.banCount = banCount; }
    public Timestamp getBannedUntil() { return bannedUntil; } public void setBannedUntil(Timestamp bannedUntil) { this.bannedUntil = bannedUntil; }
    public int getTotalExchanges() { return totalExchanges; } public void setTotalExchanges(int totalExchanges) { this.totalExchanges = totalExchanges; }
    public double getAverageRating() { return averageRating; } public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
}