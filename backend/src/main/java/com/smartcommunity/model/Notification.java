package com.smartcommunity.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long announcementId;
    private Boolean isRead;
    private Timestamp readAt;
    private Timestamp createdAt;

    private String announcementTitle;
    private String announcementContent;
    private Announcement.Urgency announcementUrgency;
    private Timestamp announcementCreatedAt;

    public Notification() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(Long announcementId) {
        this.announcementId = announcementId;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public Timestamp getReadAt() {
        return readAt;
    }

    public void setReadAt(Timestamp readAt) {
        this.readAt = readAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getAnnouncementTitle() {
        return announcementTitle;
    }

    public void setAnnouncementTitle(String announcementTitle) {
        this.announcementTitle = announcementTitle;
    }

    public String getAnnouncementContent() {
        return announcementContent;
    }

    public void setAnnouncementContent(String announcementContent) {
        this.announcementContent = announcementContent;
    }

    public Announcement.Urgency getAnnouncementUrgency() {
        return announcementUrgency;
    }

    public void setAnnouncementUrgency(Announcement.Urgency announcementUrgency) {
        this.announcementUrgency = announcementUrgency;
    }

    public Timestamp getAnnouncementCreatedAt() {
        return announcementCreatedAt;
    }

    public void setAnnouncementCreatedAt(Timestamp announcementCreatedAt) {
        this.announcementCreatedAt = announcementCreatedAt;
    }
}
