package com.smartcommunity.dao;

import com.smartcommunity.model.Notification;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDao.class);
    private static final int BATCH_SIZE = 500;

    public void batchInsert(Long announcementId, List<Long> userIds) {
        String sql = "INSERT INTO notifications (announcement_id, user_id) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            int count = 0;
            for (Long userId : userIds) {
                stmt.setLong(1, announcementId);
                stmt.setLong(2, userId);
                stmt.addBatch();
                count++;
                if (count % BATCH_SIZE == 0) {
                    stmt.executeBatch();
                    conn.commit();
                }
            }
            if (count % BATCH_SIZE != 0) {
                stmt.executeBatch();
            }
            conn.commit();
            conn.setAutoCommit(true);
            logger.info("Batch inserted {} notifications for announcement {}", count, announcementId);
        } catch (SQLException e) {
            logger.error("Error batch inserting notifications for announcement: {}", announcementId, e);
        }
    }

    public List<Notification> findByUserId(Long userId, Boolean isRead) {
        List<Notification> notifications = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT n.*, a.title AS announcement_title, a.content AS announcement_content, ")
           .append("a.urgency AS announcement_urgency ")
           .append("FROM notifications n ")
           .append("LEFT JOIN announcements a ON n.announcement_id = a.id ")
           .append("WHERE n.user_id = ?");

        if (isRead != null) {
            sql.append(" AND n.is_read = ?");
        }
        sql.append(" ORDER BY n.created_at DESC");

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            stmt.setLong(1, userId);
            if (isRead != null) {
                stmt.setInt(2, isRead ? 1 : 0);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding notifications for user: {}", userId, e);
        }
        return notifications;
    }

    public int getUnreadCount(Long userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting unread count for user: {}", userId, e);
        }
        return 0;
    }

    public boolean markAsRead(Long notificationId, Long userId) {
        String sql = "UPDATE notifications SET is_read = 1, read_at = CURRENT_TIMESTAMP WHERE id = ? AND user_id = ? AND is_read = 0";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, notificationId);
            stmt.setLong(2, userId);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error marking notification as read: {}", notificationId, e);
        }
        return false;
    }

    public int getReadCountByAnnouncementId(Long announcementId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE announcement_id = ? AND is_read = 1";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, announcementId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting read count for announcement: {}", announcementId, e);
        }
        return 0;
    }

    public int getTotalCountByAnnouncementId(Long announcementId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE announcement_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, announcementId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting total count for announcement: {}", announcementId, e);
        }
        return 0;
    }

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setAnnouncementId(rs.getLong("announcement_id"));
        notification.setUserId(rs.getLong("user_id"));
        notification.setIsRead(rs.getInt("is_read") == 1);
        notification.setCreatedAt(rs.getTimestamp("created_at"));
        notification.setReadAt(rs.getTimestamp("read_at"));
        notification.setAnnouncementTitle(rs.getString("announcement_title"));
        notification.setAnnouncementContent(rs.getString("announcement_content"));
        notification.setAnnouncementUrgency(rs.getString("announcement_urgency"));
        return notification;
    }
}
