package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.Notification;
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

public class NotificationServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(NotificationServlet.class);
    private AnnouncementService announcementService;

    @Override
    public void init() throws ServletException {
        announcementService = new AnnouncementService();
        logger.info("NotificationServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/list".equals(pathInfo)) {
            handleList(request, response);
        } else if ("/unread-count".equals(pathInfo)) {
            handleUnreadCount(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo != null && pathInfo.startsWith("/read/")) {
            handleMarkAsRead(request, response, pathInfo);
        } else if ("/read-all".equals(pathInfo)) {
            handleMarkAllAsRead(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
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

            String isReadParam = request.getParameter("isRead");
            Boolean isRead = null;
            if (isReadParam != null && !isReadParam.isEmpty()) {
                isRead = Boolean.parseBoolean(isReadParam);
            }

            List<Notification> notifications = announcementService.getUserNotifications(currentUser.getId(), isRead);
            JsonUtil.writeJson(response, ApiResponse.success(notifications));
        } catch (Exception e) {
            logger.error("Get notification list error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取通知列表失败"));
        }
    }

    private void handleUnreadCount(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            int count = announcementService.getUnreadCount(currentUser.getId());
            Map<String, Object> data = new HashMap<>();
            data.put("unreadCount", count);
            JsonUtil.writeJson(response, ApiResponse.success(data));
        } catch (Exception e) {
            logger.error("Get unread count error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取未读数量失败"));
        }
    }

    private void handleMarkAsRead(HttpServletRequest request, HttpServletResponse response, String pathInfo)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            String idStr = pathInfo.substring("/read/".length());
            Long notificationId = Long.parseLong(idStr);

            boolean success = announcementService.markNotificationAsRead(notificationId, currentUser.getId());
            if (success) {
                JsonUtil.writeJson(response, ApiResponse.success("标记已读成功", null));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest("标记已读失败，通知不存在或已是已读状态"));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的通知ID"));
        } catch (Exception e) {
            logger.error("Mark notification as read error", e);
            JsonUtil.writeJson(response, ApiResponse.error("标记已读失败"));
        }
    }

    private void handleMarkAllAsRead(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            List<Notification> unreadNotifications = announcementService.getUserNotifications(currentUser.getId(), false);
            int count = 0;
            for (Notification n : unreadNotifications) {
                if (announcementService.markNotificationAsRead(n.getId(), currentUser.getId())) {
                    count++;
                }
            }
            JsonUtil.writeJson(response, ApiResponse.success("已将" + count + "条通知标记为已读", null));
        } catch (Exception e) {
            logger.error("Mark all notifications as read error", e);
            JsonUtil.writeJson(response, ApiResponse.error("全部标记已读失败"));
        }
    }
}
