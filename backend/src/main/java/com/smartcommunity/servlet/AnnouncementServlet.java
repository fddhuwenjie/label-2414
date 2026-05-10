package com.smartcommunity.servlet;

import com.smartcommunity.model.Announcement;
import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.AnnouncementService;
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
    private AnnouncementService announcementService;

    @Override
    public void init() throws ServletException {
        announcementService = new AnnouncementService();
        logger.info("AnnouncementServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if ("/publish".equals(pathInfo)) {
            handlePublish(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/list".equals(pathInfo)) {
            handleList(request, response);
        } else if ("/my".equals(pathInfo)) {
            handleMyAnnouncements(request, response);
        } else if (pathInfo != null && pathInfo.startsWith("/stats/")) {
            handleStats(request, response, pathInfo);
        } else if (pathInfo != null && pathInfo.length() > 1) {
            handleDetail(request, response, pathInfo);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    private void handlePublish(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            if (currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("仅物业管理员可发布公告"));
                return;
            }

            Map<String, Object> data = JsonUtil.readJson(request, HashMap.class);

            String title = (String) data.get("title");
            String content = (String) data.get("content");
            String urgencyStr = (String) data.get("urgency");
            String targetRoleStr = (String) data.get("targetRole");

            if (title == null || title.trim().isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("公告标题不能为空"));
                return;
            }
            if (content == null || content.trim().isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("公告正文不能为空"));
                return;
            }

            Announcement announcement = new Announcement();
            announcement.setTitle(title.trim());
            announcement.setContent(content.trim());
            announcement.setAuthorId(currentUser.getId());

            try {
                announcement.setUrgency(Announcement.Urgency.valueOf(
                        urgencyStr != null ? urgencyStr.toUpperCase() : "NORMAL"));
            } catch (IllegalArgumentException e) {
                announcement.setUrgency(Announcement.Urgency.NORMAL);
            }

            try {
                announcement.setTargetRole(Announcement.TargetRole.valueOf(
                        targetRoleStr != null ? targetRoleStr.toUpperCase() : "ALL"));
            } catch (IllegalArgumentException e) {
                announcement.setTargetRole(Announcement.TargetRole.ALL);
            }

            Announcement created = announcementService.publishAnnouncement(announcement);
            if (created != null) {
                JsonUtil.writeJson(response, ApiResponse.success("公告发布成功", created));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("公告发布失败"));
            }
        } catch (Exception e) {
            logger.error("Publish announcement error", e);
            JsonUtil.writeJson(response, ApiResponse.error("发布公告失败，请稍后重试"));
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            List<Announcement> announcements;
            if (currentUser.getRole() == User.Role.ADMIN) {
                announcements = announcementService.getAllAnnouncements();
            } else {
                announcements = announcementService.getAllAnnouncements();
            }
            JsonUtil.writeJson(response, ApiResponse.success(announcements));
        } catch (Exception e) {
            logger.error("List announcements error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告列表失败"));
        }
    }

    private void handleMyAnnouncements(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            List<Announcement> announcements = announcementService.getAnnouncementsByAuthor(currentUser.getId());
            JsonUtil.writeJson(response, ApiResponse.success(announcements));
        } catch (Exception e) {
            logger.error("Get my announcements error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取我的公告失败"));
        }
    }

    private void handleDetail(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {
        try {
            String idStr = pathInfo.substring(1);
            Long id = Long.parseLong(idStr);
            Announcement announcement = announcementService.getAnnouncementDetail(id);
            if (announcement != null) {
                JsonUtil.writeJson(response, ApiResponse.success(announcement));
            } else {
                JsonUtil.writeJson(response, ApiResponse.notFound("公告不存在"));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的公告ID"));
        } catch (Exception e) {
            logger.error("Get announcement detail error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告详情失败"));
        }
    }

    private void handleStats(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null || currentUser.getRole() != User.Role.ADMIN) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("仅物业管理员可查看统计"));
                return;
            }

            String idStr = pathInfo.substring("/stats/".length());
            Long id = Long.parseLong(idStr);
            Map<String, Object> stats = announcementService.getAnnouncementStats(id);
            JsonUtil.writeJson(response, ApiResponse.success(stats));
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的公告ID"));
        } catch (Exception e) {
            logger.error("Get announcement stats error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告统计失败"));
        }
    }
}
