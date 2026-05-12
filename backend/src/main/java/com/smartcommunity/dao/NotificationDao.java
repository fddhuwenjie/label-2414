package com.smartcommunity.dao;

import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.Notification;
import com.smartcommunity.model.User;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDao.class);

    public void batchCreateNotifications(Long announcementId, List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        String sql = "INSERT IGNORE INTO notifications (user_id, announcement_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            int batchSize = 0;
            for (Long userId : userIds) {
                stmt.setLong(1, userId);
                stmt.setLong(2, announcementId);
                stmt.addBatch();
                batchSize++;
                
                if (batchSize % 1000 == 0) {
                    stmt.executeBatch();
                    conn.commit();
                    logger.debug("Executed batch insert of {} notifications", batchSize);
                }
            }
            
            if (batchSize % 1000 != 0) {
                stmt.executeBatch();
                conn.commit();
            }
            
            logger.info("Successfully created {} notifications for announcement {}", batchSize, announcementId);
            
        } catch (SQLException e) {
            logger.error("Error batch creating notifications for announcement: {}", announcementId, e);
            try (Connection conn = DatabaseUtil.getConnection()) {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                logger.error("Error rolling back transaction", rollbackEx);
            }
        }
    }

    public Notification findById(Long id) {
        String sql = "SELECT n.*, a.title as announcement_title, a.content as announcement_content, " +
                     "a.priority as announcement_priority, a.publish_time as announcement_publish_time, " +
                     "u.real_name as publisher_name " +
                     "FROM notifications n " +
                     "LEFT JOIN announcements a ON n.announcement_id = a.id " +
                     "LEFT JOIN users u ON a.publisher_id = u.id " +
                     "WHERE n.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNotification(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding notification by id: {}", id, e);
        }
        return null;
    }

    public List<Notification> findByUserId(Long userId, Boolean isRead, int page, int pageSize) {
        List<Notification> notifications = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT n.*, a.title as announcement_title, a.content as announcement_content, " +
            "a.priority as announcement_priority, a.publish_time as announcement_publish_time, " +
            "u.real_name as publisher_name " +
            "FROM notifications n " +
            "LEFT JOIN announcements a ON n.announcement_id = a.id " +
            "LEFT JOIN users u ON a.publisher_id = u.id " +
            "WHERE n.user_id = ? AND a.status = 1 "
        );
        
        if (isRead != null) {
            sql.append("AND n.is_read = ? ");
        }
        
        sql.append("ORDER BY a.publish_time DESC LIMIT ? OFFSET ?");
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            stmt.setLong(paramIndex++, userId);
            
            if (isRead != null) {
                stmt.setInt(paramIndex++, isRead ? 1 : 0);
            }
            
            stmt.setInt(paramIndex++, pageSize);
            stmt.setInt(paramIndex, (page - 1) * pageSize);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding notifications by user id: {}", userId, e);
        }
        return notifications;
    }

    public int countByUserId(Long userId, Boolean isRead) {
        StringBuilder sql = new StringBuilder(
            "SELECT COUNT(*) FROM notifications n " +
            "LEFT JOIN announcements a ON n.announcement_id = a.id " +
            "WHERE n.user_id = ? AND a.status = 1 "
        );
        
        if (isRead != null) {
            sql.append("AND n.is_read = ?");
        }
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int paramIndex = 1;
            stmt.setLong(paramIndex++, userId);
            
            if (isRead != null) {
                stmt.setInt(paramIndex, isRead ? 1 : 0);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error counting notifications by user id: {}", userId, e);
        }
        return 0;
    }

    public int countUnreadByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM notifications n " +
                     "LEFT JOIN announcements a ON n.announcement_id = a.id " +
                     "WHERE n.user_id = ? AND n.is_read = 0 AND a.status = 1";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error counting unread notifications by user id: {}", userId, e);
        }
        return 0;
    }

    public boolean markAsRead(Long id, Long userId) {
        String sql = "UPDATE notifications SET is_read = 1, read_time = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            stmt.setLong(2, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error marking notification as read: {}", id, e);
        }
        return false;
    }

    public boolean markAllAsRead(Long userId) {
        String sql = "UPDATE notifications SET is_read = 1, read_time = CURRENT_TIMESTAMP WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Marked {} notifications as read for user {}", affectedRows, userId);
            return true;
        } catch (SQLException e) {
            logger.error("Error marking all notifications as read for user: {}", userId, e);
        }
        return false;
    }

    public boolean markByAnnouncementAsRead(Long announcementId, Long userId) {
        String sql = "UPDATE notifications SET is_read = 1, read_time = CURRENT_TIMESTAMP " +
                     "WHERE announcement_id = ? AND user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, announcementId);
            stmt.setLong(2, userId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error marking notification as read for announcement: {}, user: {}", announcementId, userId, e);
        }
        return false;
    }

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setUserId(rs.getLong("user_id"));
        notification.setAnnouncementId(rs.getLong("announcement_id"));
        notification.setIsRead(rs.getInt("is_read") == 1);
        notification.setReadTime(rs.getTimestamp("read_time"));
        notification.setCreatedAt(rs.getTimestamp("created_at"));
        notification.setAnnouncementTitle(rs.getString("announcement_title"));
        notification.setAnnouncementContent(rs.getString("announcement_content"));
        
        String priority = rs.getString("announcement_priority");
        if (priority != null) {
            notification.setAnnouncementPriority(Announcement.Priority.valueOf(priority));
        }
        
        notification.setAnnouncementPublishTime(rs.getTimestamp("announcement_publish_time"));
        notification.setPublisherName(rs.getString("publisher_name"));
        return notification;
    }
}
