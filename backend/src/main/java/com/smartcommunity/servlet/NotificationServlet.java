package com.smartcommunity.servlet;

import com.smartcommunity.dao.NotificationDao;
import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.Notification;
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

public class NotificationServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(NotificationServlet.class);
    private NotificationDao notificationDao;

    @Override
    public void init() throws ServletException {
        notificationDao = new NotificationDao();
        logger.info("NotificationServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || "/list".equals(pathInfo)) {
            handleGetNotifications(request, response);
        } else if ("/unread-count".equals(pathInfo)) {
            handleGetUnreadCount(request, response);
        } else if (pathInfo.startsWith("/detail/")) {
            handleGetNotificationDetail(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo.startsWith("/read/")) {
            handleMarkAsRead(request, response);
        } else if ("/read-all".equals(pathInfo)) {
            handleMarkAllAsRead(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    private void handleGetNotifications(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            int page = 1;
            int pageSize = 20;
            Boolean isRead = null;

            String pageParam = request.getParameter("page");
            String pageSizeParam = request.getParameter("pageSize");
            String isReadParam = request.getParameter("isRead");

            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
            }
            if (pageSizeParam != null) {
                pageSize = Integer.parseInt(pageSizeParam);
            }
            if (isReadParam != null && !isReadParam.isEmpty()) {
                isRead = "true".equals(isReadParam) || "1".equals(isReadParam);
            }

            List<Notification> notifications = notificationDao.findByUserId(currentUser.getId(), isRead, page, pageSize);
            int total = notificationDao.countByUserId(currentUser.getId(), isRead);

            Map<String, Object> result = new HashMap<>();
            result.put("list", notifications);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("total", total);

            JsonUtil.writeJson(response, ApiResponse.success(result));
        } catch (Exception e) {
            logger.error("Get notifications error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取通知列表失败"));
        }
    }

    private void handleGetUnreadCount(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            int count = notificationDao.countUnreadByUserId(currentUser.getId());

            Map<String, Object> result = new HashMap<>();
            result.put("unreadCount", count);

            JsonUtil.writeJson(response, ApiResponse.success(result));
        } catch (Exception e) {
            logger.error("Get unread count error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取未读数量失败"));
        }
    }

    private void handleGetNotificationDetail(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            Notification notification = notificationDao.findById(id);
            if (notification == null) {
                JsonUtil.writeJson(response, ApiResponse.notFound("通知不存在"));
                return;
            }

            if (!notification.getUserId().equals(currentUser.getId())) {
                JsonUtil.writeJson(response, ApiResponse.forbidden("无权限查看此通知"));
                return;
            }

            if (!notification.getIsRead()) {
                notificationDao.markAsRead(id, currentUser.getId());
                notification.setIsRead(true);
            }

            JsonUtil.writeJson(response, ApiResponse.success(notification));
        } catch (Exception e) {
            logger.error("Get notification detail error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取通知详情失败"));
        }
    }

    private void handleMarkAsRead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            String pathInfo = request.getPathInfo();
            Long id = Long.parseLong(pathInfo.substring(pathInfo.lastIndexOf('/') + 1));

            boolean success = notificationDao.markAsRead(id, currentUser.getId());
            if (success) {
                JsonUtil.writeJson(response, ApiResponse.success("标记已读成功", null));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("标记已读失败"));
            }
        } catch (Exception e) {
            logger.error("Mark notification as read error", e);
            JsonUtil.writeJson(response, ApiResponse.error("标记已读失败，请稍后重试"));
        }
    }

    private void handleMarkAllAsRead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            boolean success = notificationDao.markAllAsRead(currentUser.getId());
            if (success) {
                JsonUtil.writeJson(response, ApiResponse.success("全部标记已读成功", null));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("操作失败"));
            }
        } catch (Exception e) {
            logger.error("Mark all notifications as read error", e);
            JsonUtil.writeJson(response, ApiResponse.error("操作失败，请稍后重试"));
        }
    }
}
