package com.skillexchange.model;

import java.sql.Timestamp;

public class Course {
    private int id; private int userId; private int skillId; private String title; private String description;
    private String level; private String filePath; private String fileName; private String fileType;
    private Timestamp createdAt; private boolean isActive;
    private String username; private String skillName; private double averageRating;
    
    public Course() {}
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; } public void setUserId(int userId) { this.userId = userId; }
    public int getSkillId() { return skillId; } public void setSkillId(int skillId) { this.skillId = skillId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getLevel() { return level; } public void setLevel(String level) { this.level = level; }
    public String getFilePath() { return filePath; } public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getFileName() { return fileName; } public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; } public void setFileType(String fileType) { this.fileType = fileType; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public boolean isActive() { return isActive; } public void setActive(boolean active) { isActive = active; }
    public String getUsername() { return username; } public void setUsername(String username) { this.username = username; }
    public String getSkillName() { return skillName; } public void setSkillName(String skillName) { this.skillName = skillName; }
    public double getAverageRating() { return averageRating; } public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
}