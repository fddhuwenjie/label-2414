package com.smartcommunity.service;

import com.smartcommunity.dao.NotificationDao;
import com.smartcommunity.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationDao notificationDao;

    public NotificationService() {
        this.notificationDao = new NotificationDao();
    }

    public Map<String, Object> getNotifications(Long userId, Boolean isRead, int page, int pageSize) {
        try {
            int offset = (page - 1) * pageSize;
            List<Notification> notifications = notificationDao.findByUserId(userId, isRead, offset, pageSize);
            int total = notificationDao.countByUserId(userId, isRead);
            
            return Map.of(
                "success", true,
                "notifications", notifications,
                "total", total,
                "page", page,
                "pageSize", pageSize
            );
        } catch (SQLException e) {
            logger.error("Failed to get notifications for user {}", userId, e);
            return Map.of(
                "success", false,
                "message", "获取通知列表失败：" + e.getMessage()
            );
        }
    }

    public Map<String, Object> getUnreadCount(Long userId) {
        try {
            int count = notificationDao.getUnreadCount(userId);
            return Map.of(
                "success", true,
                "unreadCount", count
            );
        } catch (SQLException e) {
            logger.error("Failed to get unread count for user {}", userId, e);
            return Map.of(
                "success", false,
                "message", "获取未读数量失败：" + e.getMessage()
            );
        }
    }

    public Map<String, Object> markAsRead(Long id, Long userId) {
        try {
            Notification notification = notificationDao.markAsRead(id, userId);
            if (notification == null) {
                return Map.of(
                    "success", false,
                    "message", "通知不存在或无权操作"
                );
            }
            return Map.of(
                "success", true,
                "notification", notification
            );
        } catch (SQLException e) {
            logger.error("Failed to mark notification as read for user {}", userId, e);
            return Map.of(
                "success", false,
                "message", "标记已读失败：" + e.getMessage()
            );
        }
    }
}
