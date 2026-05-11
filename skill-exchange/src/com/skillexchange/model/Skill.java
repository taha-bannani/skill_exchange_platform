package com.skillexchange.model;

import java.sql.Timestamp;

public class Skill {
    private int id; private String name; private String category; private String description;
    private int offerCount; private int requestCount; private double trendingScore; private Timestamp createdAt;
    
    public Skill() {}
    public Skill(int id, String name, String category, String description, int offerCount, int requestCount, double trendingScore, Timestamp createdAt) {
        this.id = id; this.name = name; this.category = category; this.description = description;
        this.offerCount = offerCount; this.requestCount = requestCount; this.trendingScore = trendingScore; this.createdAt = createdAt;
    }
    
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public int getOfferCount() { return offerCount; } public void setOfferCount(int offerCount) { this.offerCount = offerCount; }
    public int getRequestCount() { return requestCount; } public void setRequestCount(int requestCount) { this.requestCount = requestCount; }
    public double getTrendingScore() { return trendingScore; } public void setTrendingScore(double trendingScore) { this.trendingScore = trendingScore; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}