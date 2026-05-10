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
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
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
        
        if (pathInfo == null) {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");

        if (currentUser.getRole() != User.Role.ADMIN) {
            JsonUtil.writeJson(response, ApiResponse.forbidden("只有物业管理员可以发布公告"));
            return;
        }

        switch (pathInfo) {
            case "/create":
                handleCreate(request, response, currentUser);
                break;
            default:
                JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            pathInfo = "/";
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");

        if (currentUser.getRole() != User.Role.ADMIN) {
            JsonUtil.writeJson(response, ApiResponse.forbidden("无权限访问"));
            return;
        }

        switch (pathInfo) {
            case "/":
            case "/list":
                handleList(response);
                break;
            case "/stats":
                handleStats(request, response);
                break;
            default:
                JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        try {
            Map<String, Object> data = JsonUtil.readJson(request, HashMap.class);
            
            Announcement announcement = new Announcement();
            announcement.setTitle((String) data.get("title"));
            announcement.setContent((String) data.get("content"));
            announcement.setTargetRoles((String) data.get("targetRoles"));
            announcement.setCreatedBy(currentUser.getId());
            
            String urgencyStr = (String) data.get("urgency");
            if (urgencyStr != null) {
                announcement.setUrgency(Announcement.Urgency.valueOf(urgencyStr.toUpperCase()));
            } else {
                announcement.setUrgency(Announcement.Urgency.MEDIUM);
            }

            Map<String, Object> result = announcementService.createAnnouncement(announcement);
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success("公告发布成功", result));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (Exception e) {
            logger.error("Create announcement error", e);
            JsonUtil.writeJson(response, ApiResponse.error("发布公告失败，请稍后重试"));
        }
    }

    private void handleList(HttpServletResponse response) throws IOException {
        try {
            Map<String, Object> result = announcementService.getAllAnnouncements();
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success(result.get("announcements")));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (Exception e) {
            logger.error("List announcements error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告列表失败，请稍后重试"));
        }
    }

    private void handleStats(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String idStr = request.getParameter("id");
            if (idStr == null || idStr.isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("缺少公告ID"));
                return;
            }
            
            Long id = Long.parseLong(idStr);
            Map<String, Object> result = announcementService.getAnnouncementStats(id);
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success(result.get("announcement")));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的公告ID"));
        } catch (Exception e) {
            logger.error("Get announcement stats error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取公告统计失败，请稍后重试"));
        }
    }
}
