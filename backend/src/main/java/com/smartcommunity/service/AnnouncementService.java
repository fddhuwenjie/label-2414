package com.smartcommunity.service;

import com.smartcommunity.dao.AnnouncementDao;
import com.smartcommunity.dao.NotificationDao;
import com.smartcommunity.dao.UserDao;
import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.Notification;
import com.smartcommunity.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnnouncementService {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementService.class);
    private final AnnouncementDao announcementDao;
    private final NotificationDao notificationDao;
    private final UserDao userDao;

    public AnnouncementService() {
        this.announcementDao = new AnnouncementDao();
        this.notificationDao = new NotificationDao();
        this.userDao = new UserDao();
    }

    public Announcement publishAnnouncement(Announcement announcement) {
        Announcement created = announcementDao.create(announcement);
        if (created != null) {
            List<Long> targetUserIds = getTargetUserIds(announcement.getTargetRole());
            if (!targetUserIds.isEmpty()) {
                notificationDao.batchInsert(created.getId(), targetUserIds);
                logger.info("Published announcement {} and created {} notifications", created.getId(), targetUserIds.size());
            }
        }
        return created;
    }

    private List<Long> getTargetUserIds(Announcement.TargetRole targetRole) {
        List<User> users;
        if (targetRole == Announcement.TargetRole.ALL) {
            users = new ArrayList<>();
            users.addAll(userDao.findByRole(User.Role.RESIDENT));
            users.addAll(userDao.findByRole(User.Role.PROVIDER));
        } else {
            User.Role role = User.Role.valueOf(targetRole.name());
            users = userDao.findByRole(role);
        }
        return users.stream().map(User::getId).collect(Collectors.toList());
    }

    public List<Announcement> getAllAnnouncements() {
        List<Announcement> announcements = announcementDao.findAll();
        for (Announcement a : announcements) {
            a.setTotalReadCount(notificationDao.getReadCountByAnnouncementId(a.getId()));
            a.setTotalUserCount(notificationDao.getTotalCountByAnnouncementId(a.getId()));
        }
        return announcements;
    }

    public List<Announcement> getAnnouncementsByAuthor(Long authorId) {
        List<Announcement> announcements = announcementDao.findByAuthorId(authorId);
        for (Announcement a : announcements) {
            a.setTotalReadCount(notificationDao.getReadCountByAnnouncementId(a.getId()));
            a.setTotalUserCount(notificationDao.getTotalCountByAnnouncementId(a.getId()));
        }
        return announcements;
    }

    public Announcement getAnnouncementDetail(Long id) {
        Announcement announcement = announcementDao.findById(id);
        if (announcement != null) {
            announcement.setTotalReadCount(notificationDao.getReadCountByAnnouncementId(id));
            announcement.setTotalUserCount(notificationDao.getTotalCountByAnnouncementId(id));
        }
        return announcement;
    }

    public Map<String, Object> getAnnouncementStats(Long announcementId) {
        Map<String, Object> stats = new HashMap<>();
        int readCount = notificationDao.getReadCountByAnnouncementId(announcementId);
        int totalCount = notificationDao.getTotalCountByAnnouncementId(announcementId);
        stats.put("announcementId", announcementId);
        stats.put("readCount", readCount);
        stats.put("totalCount", totalCount);
        stats.put("unreadCount", totalCount - readCount);
        return stats;
    }

    public List<Notification> getUserNotifications(Long userId, Boolean isRead) {
        return notificationDao.findByUserId(userId, isRead);
    }

    public int getUnreadCount(Long userId) {
        return notificationDao.getUnreadCount(userId);
    }

    public boolean markNotificationAsRead(Long notificationId, Long userId) {
        return notificationDao.markAsRead(notificationId, userId);
    }
}
