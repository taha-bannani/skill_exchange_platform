package com.skillexchange.model;

import java.sql.Timestamp;

public class Exchange {
    private int id; private int requesterId; private int receiverId; private int skillOfferedId; private int skillRequestedId;
    private Integer courseOfferedId; private Integer courseRequestedId; private String status; private String matchingType;
    private Timestamp createdAt; private Timestamp updatedAt; private Timestamp completedAt;
    private String requesterUsername; private String receiverUsername; private String skillOfferedName; private String skillRequestedName;
    private String courseOfferedTitle; private String courseRequestedTitle;
    
    public Exchange() {}
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getRequesterId() { return requesterId; } public void setRequesterId(int requesterId) { this.requesterId = requesterId; }
    public int getReceiverId() { return receiverId; } public void setReceiverId(int receiverId) { this.receiverId = receiverId; }
    public int getSkillOfferedId() { return skillOfferedId; } public void setSkillOfferedId(int skillOfferedId) { this.skillOfferedId = skillOfferedId; }
    public int getSkillRequestedId() { return skillRequestedId; } public void setSkillRequestedId(int skillRequestedId) { this.skillRequestedId = skillRequestedId; }
    public Integer getCourseOfferedId() { return courseOfferedId; } public void setCourseOfferedId(Integer courseOfferedId) { this.courseOfferedId = courseOfferedId; }
    public Integer getCourseRequestedId() { return courseRequestedId; } public void setCourseRequestedId(Integer courseRequestedId) { this.courseRequestedId = courseRequestedId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getMatchingType() { return matchingType; } public void setMatchingType(String matchingType) { this.matchingType = matchingType; }
    public Timestamp getCreatedAt() { return createdAt; } public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; } public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public Timestamp getCompletedAt() { return completedAt; } public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
    public String getRequesterUsername() { return requesterUsername; } public void setRequesterUsername(String requesterUsername) { this.requesterUsername = requesterUsername; }
    public String getReceiverUsername() { return receiverUsername; } public void setReceiverUsername(String receiverUsername) { this.receiverUsername = receiverUsername; }
    public String getSkillOfferedName() { return skillOfferedName; } public void setSkillOfferedName(String skillOfferedName) { this.skillOfferedName = skillOfferedName; }
    public String getSkillRequestedName() { return skillRequestedName; } public void setSkillRequestedName(String skillRequestedName) { this.skillRequestedName = skillRequestedName; }
    public String getCourseOfferedTitle() { return courseOfferedTitle; } public void setCourseOfferedTitle(String courseOfferedTitle) { this.courseOfferedTitle = courseOfferedTitle; }
    public String getCourseRequestedTitle() { return courseRequestedTitle; } public void setCourseRequestedTitle(String courseRequestedTitle) { this.courseRequestedTitle = courseRequestedTitle; }
}