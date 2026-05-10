package com.smartcommunity.dao;

import com.smartcommunity.model.Announcement;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDao {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementDao.class);

    public Announcement create(Announcement announcement) {
        String sql = "INSERT INTO announcements (title, content, urgency, target_role, author_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, announcement.getTitle());
            stmt.setString(2, announcement.getContent());
            stmt.setString(3, announcement.getUrgency().name());
            stmt.setString(4, announcement.getTargetRole().name());
            stmt.setLong(5, announcement.getAuthorId());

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
        String sql = "SELECT a.*, u.real_name AS author_name FROM announcements a " +
                     "LEFT JOIN users u ON a.author_id = u.id WHERE a.id = ?";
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

    public List<Announcement> findAll() {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name AS author_name FROM announcements a " +
                     "LEFT JOIN users u ON a.author_id = u.id ORDER BY a.created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                announcements.add(mapResultSetToAnnouncement(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all announcements", e);
        }
        return announcements;
    }

    public List<Announcement> findByAuthorId(Long authorId) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name AS author_name FROM announcements a " +
                     "LEFT JOIN users u ON a.author_id = u.id WHERE a.author_id = ? ORDER BY a.created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, authorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    announcements.add(mapResultSetToAnnouncement(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding announcements by author: {}", authorId, e);
        }
        return announcements;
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

    private Announcement mapResultSetToAnnouncement(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setId(rs.getLong("id"));
        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));
        announcement.setUrgency(Announcement.Urgency.valueOf(rs.getString("urgency")));
        announcement.setTargetRole(Announcement.TargetRole.valueOf(rs.getString("target_role")));
        announcement.setAuthorId(rs.getLong("author_id"));
        announcement.setAuthorName(rs.getString("author_name"));
        announcement.setCreatedAt(rs.getTimestamp("created_at"));
        announcement.setUpdatedAt(rs.getTimestamp("updated_at"));
        return announcement;
    }
}
