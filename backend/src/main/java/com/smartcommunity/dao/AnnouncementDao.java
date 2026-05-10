package com.smartcommunity.dao;

import com.smartcommunity.model.Announcement;
import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDao {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementDao.class);

    public Announcement create(Announcement announcement) throws SQLException {
        String sql = "INSERT INTO announcements (title, content, urgency, target_roles, created_by) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, announcement.getTitle());
            stmt.setString(2, announcement.getContent());
            stmt.setString(3, announcement.getUrgency().name());
            stmt.setString(4, announcement.getTargetRoles());
            stmt.setLong(5, announcement.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        announcement.setId(rs.getLong(1));
                    }
                }
            }
            
            logger.info("Created announcement: {}", announcement.getId());
            return announcement;
        }
    }

    public Announcement findById(Long id) throws SQLException {
        String sql = "SELECT * FROM announcements WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Announcement> findAllWithStats() throws SQLException {
        String sql = "SELECT a.*, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id) as total_count, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id AND n.is_read = 1) as read_count " +
                     "FROM announcements a ORDER BY a.created_at DESC";
        
        List<Announcement> list = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Announcement announcement = mapRow(rs);
                announcement.setTotalCount(rs.getInt("total_count"));
                announcement.setReadCount(rs.getInt("read_count"));
                list.add(announcement);
            }
        }
        return list;
    }

    public List<Long> findUserIdsByRoles(String[] roles) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder("SELECT id FROM users WHERE status = 1 AND role IN (");
        for (int i = 0; i < roles.length; i++) {
            if (i > 0) sqlBuilder.append(", ");
            sqlBuilder.append("?");
        }
        sqlBuilder.append(")");
        
        List<Long> userIds = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            for (int i = 0; i < roles.length; i++) {
                stmt.setString(i + 1, roles[i]);
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    userIds.add(rs.getLong("id"));
                }
            }
        }
        return userIds;
    }

    public Announcement getAnnouncementStats(Long announcementId) throws SQLException {
        String sql = "SELECT a.*, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id) as total_count, " +
                     "(SELECT COUNT(*) FROM notifications n WHERE n.announcement_id = a.id AND n.is_read = 1) as read_count " +
                     "FROM announcements a WHERE a.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, announcementId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Announcement announcement = mapRow(rs);
                    announcement.setTotalCount(rs.getInt("total_count"));
                    announcement.setReadCount(rs.getInt("read_count"));
                    return announcement;
                }
            }
        }
        return null;
    }

    private Announcement mapRow(ResultSet rs) throws SQLException {
        Announcement announcement = new Announcement();
        announcement.setId(rs.getLong("id"));
        announcement.setTitle(rs.getString("title"));
        announcement.setContent(rs.getString("content"));
        announcement.setUrgency(Announcement.Urgency.valueOf(rs.getString("urgency")));
        announcement.setTargetRoles(rs.getString("target_roles"));
        announcement.setCreatedBy(rs.getLong("created_by"));
        announcement.setCreatedAt(rs.getTimestamp("created_at"));
        announcement.setUpdatedAt(rs.getTimestamp("updated_at"));
        return announcement;
    }
}
