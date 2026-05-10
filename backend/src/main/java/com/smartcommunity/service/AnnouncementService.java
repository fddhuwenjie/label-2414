package com.smartcommunity.service;

import com.smartcommunity.dao.AnnouncementDao;
import com.smartcommunity.dao.NotificationDao;
import com.smartcommunity.model.Announcement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AnnouncementService {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementService.class);
    private final AnnouncementDao announcementDao;
    private final NotificationDao notificationDao;

    public AnnouncementService() {
        this.announcementDao = new AnnouncementDao();
        this.notificationDao = new NotificationDao();
    }

    public Map<String, Object> createAnnouncement(Announcement announcement) {
        try {
            Announcement created = announcementDao.create(announcement);
            
            String[] targetRoles = announcement.getTargetRoles().split(",");
            List<Long> userIds = announcementDao.findUserIdsByRoles(targetRoles);
            
            if (!userIds.isEmpty()) {
                notificationDao.batchCreate(userIds, created.getId());
            }
            
            logger.info("Announcement created successfully: {} (target users: {})", created.getId(), userIds.size());
            
            return Map.of(
                "success", true,
                "announcement", created,
                "targetUserCount", userIds.size()
            );
        } catch (SQLException e) {
            logger.error("Failed to create announcement", e);
            return Map.of(
                "success", false,
                "message", "创建公告失败：" + e.getMessage()
            );
        }
    }

    public Map<String, Object> getAllAnnouncements() {
        try {
            List<Announcement> announcements = announcementDao.findAllWithStats();
            return Map.of(
                "success", true,
                "announcements", announcements
            );
        } catch (SQLException e) {
            logger.error("Failed to get announcements", e);
            return Map.of(
                "success", false,
                "message", "获取公告列表失败：" + e.getMessage()
            );
        }
    }

    public Map<String, Object> getAnnouncementStats(Long id) {
        try {
            Announcement announcement = announcementDao.getAnnouncementStats(id);
            if (announcement == null) {
                return Map.of(
                    "success", false,
                    "message", "公告不存在"
                );
            }
            return Map.of(
                "success", true,
                "announcement", announcement
            );
        } catch (SQLException e) {
            logger.error("Failed to get announcement stats", e);
            return Map.of(
                "success", false,
                "message", "获取公告统计失败：" + e.getMessage()
            );
        }
    }
}
