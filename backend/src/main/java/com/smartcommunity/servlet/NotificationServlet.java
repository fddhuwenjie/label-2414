package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.NotificationService;
import com.smartcommunity.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

public class NotificationServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(NotificationServlet.class);
    private NotificationService notificationService;

    @Override
    public void init() throws ServletException {
        notificationService = new NotificationService();
        logger.info("NotificationServlet initialized");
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

        switch (pathInfo) {
            case "/":
            case "/list":
                handleList(request, response, currentUser);
                break;
            case "/unread-count":
                handleUnreadCount(response, currentUser);
                break;
            default:
                JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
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

        if (pathInfo.startsWith("/mark-read/")) {
            handleMarkRead(request, response, currentUser);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    private void handleList(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        try {
            int page = 1;
            int pageSize = 20;
            Boolean isRead = null;
            
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String isReadStr = request.getParameter("isRead");
            
            if (pageStr != null && !pageStr.isEmpty()) {
                page = Integer.parseInt(pageStr);
            }
            if (pageSizeStr != null && !pageSizeStr.isEmpty()) {
                pageSize = Integer.parseInt(pageSizeStr);
            }
            if (isReadStr != null && !isReadStr.isEmpty()) {
                isRead = "true".equals(isReadStr);
            }

            Map<String, Object> result = notificationService.getNotifications(
                currentUser.getId(), isRead, page, pageSize
            );
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success(result));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的参数"));
        } catch (Exception e) {
            logger.error("List notifications error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取通知列表失败，请稍后重试"));
        }
    }

    private void handleUnreadCount(HttpServletResponse response, User currentUser) throws IOException {
        try {
            Map<String, Object> result = notificationService.getUnreadCount(currentUser.getId());
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success(result.get("unreadCount")));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (Exception e) {
            logger.error("Get unread count error", e);
            JsonUtil.writeJson(response, ApiResponse.error("获取未读数量失败，请稍后重试"));
        }
    }

    private void handleMarkRead(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        try {
            String pathInfo = request.getPathInfo();
            String idStr = pathInfo.substring("/mark-read/".length());
            
            if (idStr.isEmpty()) {
                JsonUtil.writeJson(response, ApiResponse.badRequest("缺少通知ID"));
                return;
            }
            
            Long id = Long.parseLong(idStr);
            Map<String, Object> result = notificationService.markAsRead(id, currentUser.getId());
            
            if ((Boolean) result.get("success")) {
                JsonUtil.writeJson(response, ApiResponse.success("标记已读成功", result.get("notification")));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeJson(response, ApiResponse.badRequest("无效的通知ID"));
        } catch (Exception e) {
            logger.error("Mark notification read error", e);
            JsonUtil.writeJson(response, ApiResponse.error("标记已读失败，请稍后重试"));
        }
    }
}
