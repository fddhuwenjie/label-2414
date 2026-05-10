package com.smartcommunity.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class Announcement implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private Urgency urgency;
    private TargetRole targetRole;
    private Long authorId;
    private String authorName;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Integer totalReadCount;
    private Integer totalUserCount;

    public enum Urgency {
        NORMAL("普通"),
        IMPORTANT("重要"),
        URGENT("紧急");

        private final String description;

        Urgency(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum TargetRole {
        RESIDENT("居民"),
        PROVIDER("服务商"),
        ALL("全部");

        private final String description;

        TargetRole(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public Announcement() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public TargetRole getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(TargetRole targetRole) {
        this.targetRole = targetRole;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getTotalReadCount() {
        return totalReadCount;
    }

    public void setTotalReadCount(Integer totalReadCount) {
        this.totalReadCount = totalReadCount;
    }

    public Integer getTotalUserCount() {
        return totalUserCount;
    }

    public void setTotalUserCount(Integer totalUserCount) {
        this.totalUserCount = totalUserCount;
    }
}
