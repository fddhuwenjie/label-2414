package com.smartcommunity.dao;

import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.Notification;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDao.class);

    public void batchCreate(List<Long> userIds, Long announcementId) throws SQLException {
        String sql = "INSERT INTO notifications (user_id, announcement_id, is_read) VALUES (?, ?, 0)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            int batchCount = 0;
            for (Long userId : userIds) {
                stmt.setLong(1, userId);
                stmt.setLong(2, announcementId);
                stmt.addBatch();
                batchCount++;
                
                if (batchCount % 100 == 0) {
                    stmt.executeBatch();
                    stmt.clearBatch();
                }
            }
            
            if (batchCount % 100 != 0) {
                stmt.executeBatch();
            }
            
            conn.commit();
            logger.info("Batch created {} notifications for announcement {}", batchCount, announcementId);
        }
    }

    public List<Notification> findByUserId(Long userId, Boolean isRead, int offset, int limit) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT n.*, a.title as announcement_title, a.content as announcement_content, " +
            "a.urgency as announcement_urgency, a.created_at as announcement_created_at " +
            "FROM notifications n " +
            "JOIN announcements a ON n.announcement_id = a.id " +
            "WHERE n.user_id = ?"
        );
        
        List<Object> params = new ArrayList<>();
        params.add(userId);
        
        if (isRead != null) {
            sqlBuilder.append(" AND n.is_read = ?");
            params.add(isRead ? 1 : 0);
        }
        
        sqlBuilder.append(" ORDER BY a.created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
        
        List<Notification> list = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countByUserId(Long userId, Boolean isRead) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder("SELECT COUNT(*) FROM notifications WHERE user_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(userId);
        
        if (isRead != null) {
            sqlBuilder.append(" AND is_read = ?");
            params.add(isRead ? 1 : 0);
        }
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int getUnreadCount(Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public Notification markAsRead(Long id, Long userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = 1, read_at = ? WHERE id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setLong(2, id);
            stmt.setLong(3, userId);
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                logger.info("Marked notification {} as read for user {}", id, userId);
                return findById(id, userId);
            }
        }
        return null;
    }

    public Notification findById(Long id, Long userId) throws SQLException {
        String sql = "SELECT n.*, a.title as announcement_title, a.content as announcement_content, " +
                     "a.urgency as announcement_urgency, a.created_at as announcement_created_at " +
                     "FROM notifications n " +
                     "JOIN announcements a ON n.announcement_id = a.id " +
                     "WHERE n.id = ? AND n.user_id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.setLong(2, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setUserId(rs.getLong("user_id"));
        notification.setAnnouncementId(rs.getLong("announcement_id"));
        notification.setIsRead(rs.getInt("is_read") == 1);
        notification.setReadAt(rs.getTimestamp("read_at"));
        notification.setCreatedAt(rs.getTimestamp("created_at"));
        notification.setAnnouncementTitle(rs.getString("announcement_title"));
        notification.setAnnouncementContent(rs.getString("announcement_content"));
        
        String urgencyStr = rs.getString("announcement_urgency");
        if (urgencyStr != null) {
            notification.setAnnouncementUrgency(Announcement.Urgency.valueOf(urgencyStr));
        }
        
        notification.setAnnouncementCreatedAt(rs.getTimestamp("announcement_created_at"));
        return notification;
    }
}
