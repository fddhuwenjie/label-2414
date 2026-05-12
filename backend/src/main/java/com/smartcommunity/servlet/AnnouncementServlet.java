package com.smartcommunity.servlet;

import com.smartcommunity.dao.AnnouncementDao;
import com.smartcommunity.dao.NotificationDao;
import com.smartcommunity.dao.UserDao;
import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnnouncementServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AnnouncementServlet.class);
    private AnnouncementDao announcementDao;
    private NotificationDao notificationDao;
    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        announcementDao = new AnnouncementDao();
        notificationDao = new NotificationDao();
        userDao = new UserDao();
        logger.info("AnnouncementServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || "/list".equals(pathInfo)) {
            handleGetAnnouncements(request, response);
        } else if (pathInfo.startsWith("/detail/")) {
            handleGetAnnouncementDetail(request, response);
        } else if ("/my".equals(pathInfo)) {
            handleGetMyAnnouncements(request, response);
        } else if (pathInfo.startsWith("/stats/")) {
            handleGetAnnouncementStats(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if ("/publish".equals(pathInfo)) {
            handlePublishAnnouncement(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo.startsWith("/revoke/")) {
            handleRevokeAnnouncement(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo.startsWith("/delete/")) {
            handleDeleteAnnouncement(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    private void handlePublishAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("只有管理员可以发布公告"));
                return;
            }

            Map<String, Object> requestData = JsonUtil.readJson(request, HashMap.class);

            String title = (String) requestData.get("title");
            String content = (String) requestData.get("content");
            String priorityStr = (String) requestData.get("priority");
            @SuppressWarnings("unchecked")
            List<String> targetRoles = (List<String>) requestData.get("targetRoles");

            if (title == null || title.trim().isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("公告标题不能为空"));
                return;
            }
            if (content == null || content.trim().isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("公告内容不能为空"));
                return;
            }
            if (targetRoles == null || targetRoles.isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("请选择目标角色"));
                return;
            }

            Announcement announcement = new Announcement();
            announcement.setTitle(title);
            announcement.setContent(content);
            announcement.setPriority(Announcement.Priority.valueOf(priorityStr != null ? priorityStr : "NORMAL"));
            announcement.setTargetRoles(targetRoles);
            announcement.setPublisherId(currentUser.getId());
            announcement.setStatus(1);

            Announcement created = announcementDao.create(announcement);
            if (created != null) {
                List<Long> userIds = userDao.findUserIdsByRoles(targetRoles);
                if (!userIds.isEmpty()) {
                    notificationDao.batchCreateNotifications(created.getId(), userIds);
                }

                logger.info("Announcement published by {}: {}", currentUser.getUsername(), created.getTitle());
                JsonUtil.writeJson(response, ApiResponse.success("公告发布成功", created));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("公告发布失败"));
            }
        } catch (Exception e) {
            logger.error("Publish announcement error", e);
            JsonUtil.writeJson(response, ApiResponse.error("公告发布失败，请稍后重试"));
        }
    }

    private void handleGetAnnouncements(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            int page = 1;
            int pageSize = 10;

            String pageParam = request.getParameter("page");
            String pageSizeParam = request.getParameter("pageSize");

            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
            }
            if (pageSizeParam != null) {
                pageSize = Integer.parseInt(pageSizeParam);
            }

            List<Announcement> announcements = announcementDao.findAll(page, pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("list", announcements);
            result.put("page", page);
            result.put("pageSize", pageSize);

            JsonUtil.writeJson(response, ApiResponse.success(result));
        } catch (Exception e) {
            logger.error("Get announcements error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告列表失败"));
        }
    }

    private void handleGetMyAnnouncements(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            int page = 1;
            int pageSize = 10;

            String pageParam = request.getParameter("page");
            String pageSizeParam = request.getParameter("pageSize");

            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
            }
            if (pageSizeParam != null) {
                pageSize = Integer.parseInt(pageSizeParam);
            }

            List<Announcement> announcements = announcementDao.findByPublisher(currentUser.getId(), page, pageSize);
            int total = announcementDao.countByPublisher(currentUser.getId());

            Map<String, Object> result = new HashMap<>();
            result.put("list", announcements);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("total", total);

            JsonUtil.writeJson(response, ApiResponse.success(result));
        } catch (Exception e) {
            logger.error("Get my announcements error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取我的公告列表失败"));
        }
    }

    private void handleGetAnnouncementDetail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            Announcement announcement = announcementDao.findById(id);
            if (announcement == null) {
                JsonUtil.writeJson(response, ApiResponse.notFound("公告不存在"));
                return;
            }

            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser != null) {
                notificationDao.markByAnnouncementAsRead(id, currentUser.getId());
            }

            JsonUtil.writeJson(response, ApiResponse.success(announcement));
        } catch (Exception e) {
            logger.error("Get announcement detail error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告详情失败"));
        }
    }

    private void handleGetAnnouncementStats(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("无权限查看统计数据"));
                return;
            }

            int readCount = announcementDao.getReadStats(id);
            int totalCount = announcementDao.getTotalStats(id);

            Map<String, Object> stats = new HashMap<>();
            stats.put("readCount", readCount);
            stats.put("totalCount", totalCount);
            stats.put("unreadCount", totalCount - readCount);
            stats.put("readRate", totalCount > 0 ? Math.round((double) readCount / totalCount * 100) : 0);

            JsonUtil.writeJson(response, ApiResponse.success(stats));
        } catch (Exception e) {
            logger.error("Get announcement stats error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取统计数据失败"));
        }
    }

    private void handleRevokeAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("只有管理员可以撤销公告"));
                return;
            }

            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            boolean success = announcementDao.updateStatus(id, 2);
            if (success) {
                logger.info("Announcement revoked by {}: {}", currentUser.getUsername(), id);
                JsonUtil.writeJson(response, ApiResponse.success("公告已撤销", null));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("撤销失败"));
            }
        } catch (Exception e) {
            logger.error("Revoke announcement error", e);
            JsonUtil.writeJson(response, ApiResponse.error("撤销失败，请稍后重试"));
        }
    }

    private void handleDeleteAnnouncement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("只有管理员可以删除公告"));
                return;
            }

            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            boolean success = announcementDao.delete(id);
            if (success) {
                logger.info("Announcement deleted by {}: {}", currentUser.getUsername(), id);
                JsonUtil.writeJson(response, ApiResponse.success("公告已删除", null));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("删除失败"));
            }
        } catch (Exception e) {
            logger.error("Delete announcement error", e);
            JsonUtil.writeJson(response, ApiResponse.error("删除失败，请稍后重试"));
        }
    }
}
