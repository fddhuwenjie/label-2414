package com.smartcommunity.dao;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.User;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Type;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDao {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementDao.class);
    private static final Gson gson = new Gson();
    private static final Type ROLE_LIST_TYPE = new TypeToken<List<String>>() {}.getType();

    public Announcement create(Announcement announcement) {
        String sql = "INSERT INTO announcements (title, content, priority, target_roles, publisher_id, status, publish_time) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, announcement.getTitle());
            stmt.setString(2, announcement.getContent());
            stmt.setString(3, announcement.getPriority().name());
            stmt.setString(4, gson.toJson(announcement.getTargetRoles()));
            stmt.setLong(5, announcement.getPublisherId());
            stmt.setInt(6, announcement.getStatus() != null ? announcement.getStatus() : 1);
            stmt.setTimestamp(7, new Timestamp(System.currentTimeMillis()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        announcement.setId(generatedKeys.getLong(1));
                        logger.info("Announcement created successfully: {}", announcement.getTitle());
                        return announcement;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error creating announcement: {}", announcement.getTitle(), e);
        }
        return null;
    }

    public Announcement findById(Long id) {
        String sql = "SELECT a.*, u.real_name as publisher_name " +
                     "FROM announcements a " +
                     "LEFT JOIN users u ON a.publisher_id = u.id " +
                     "WHERE a.id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAnnouncement(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding announcement by id: {}", id, e);
        }
        return null;
    }

    public List<Announcement> findAll(int page, int pageSize) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as publisher_name " +
                     "FROM announcements a " +
                     "LEFT JOIN users u ON a.publisher_id = u.id " +
                     "WHERE a.status = 1 " +
                     "ORDER BY a.publish_time DESC " +
                     "LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, pageSize);
            stmt.setInt(2, (page - 1) * pageSize);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    announcements.add(mapResultSetToAnnouncement(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding all announcements", e);
        }
        return announcements;
    }

    public List<Announcement> findByPublisher(Long publisherId, int page, int pageSize) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as publisher_name, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id) as total_count, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id AND n.is_read = 1) as read_count " +
                     "FROM announcements a " +
                     "LEFT JOIN users u ON a.publisher_id = u.id " +
                     "WHERE a.publisher_id = ? " +
                     "ORDER BY a.publish_time DESC " +
                     "LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, publisherId);
            stmt.setInt(2, pageSize);
            stmt.setInt(3, (page - 1) * pageSize);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Announcement announcement = mapResultSetToAnnouncement(rs);
                    announcement.setTotalCount(rs.getInt("total_count"));
                    announcement.setReadCount(rs.getInt("read_count"));
                    announcements.add(announcement);
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding announcements by publisher: {}", publisherId, e);
        }
        return announcements;
    }

    public int countByPublisher(Long publisherId) {
        String sql = "SELECT COUNT(*) FROM announcements WHERE publisher_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, publisherId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error counting announcements by publisher: {}", publisherId, e);
        }
        return 0;
    }

    public List<Announcement> findByTargetRole(User.Role role, int page, int pageSize) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as publisher_name " +
                     "FROM announcements a " +
                     "LEFT JOIN users u ON a.publisher_id = u.id " +
                     "WHERE a.status = 1 " +
                     "AND JSON_CONTAINS(a.target_roles, ?) " +
                     "ORDER BY a.publish_time DESC " +
                     "LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "\"" + role.name() + "\"");
            stmt.setInt(2, pageSize);
            stmt.setInt(3, (page - 1) * pageSize);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    announcements.add(mapResultSetToAnnouncement(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding announcements by target role: {}", role, e);
        }
        return announcements;
    }

    public boolean updateStatus(Long id, int status) {
        String sql = "UPDATE announcements SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, status);
            stmt.setLong(2, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating announcement status: {}", id, e);
        }
        return false;
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM announcements WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting announcement: {}", id, e);
        }
        return false;
    }

    public int getReadStats(Long announcementId) {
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
            logger.error("Error getting read stats for announcement: {}", announcementId, e);
        }
        return 0;
    }

    public int getTotalStats(Long announcementId) {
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
            logger.error("Error getting total stats for announcement: {}", announcementId, e);
        }
        return 0;
    }

    private Announcement mapResultSetToAnnouncement(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setId(rs.getLong("id"));
        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));
        announcement.setPriority(Announcement.Priority.valueOf(rs.getString("priority")));
        
        String targetRolesJson = rs.getString("target_roles");
        if (targetRolesJson != null) {
            announcement.setTargetRoles(gson.fromJson(targetRolesJson, ROLE_LIST_TYPE));
        }
        
        announcement.setPublisherId(rs.getLong("publisher_id"));
        announcement.setPublisherName(rs.getString("publisher_name"));
        announcement.setStatus(rs.getInt("status"));
        announcement.setPublishTime(rs.getTimestamp("publish_time"));
        announcement.setCreatedAt(rs.getTimestamp("created_at"));
        announcement.setUpdatedAt(rs.getTimestamp("updated_at"));
        return announcement;
    }
}
