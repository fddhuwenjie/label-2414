package com.smartcommunity.filter;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 认证过滤器
 * Authentication Filter
 */
public class AuthenticationFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    // 不需要认证的路径
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/check"
    );

    // 需要管理员权限的路径
    private static final List<String> ADMIN_PATHS = Arrays.asList(
            "/api/admin",
            "/api/announcement/publish",
            "/api/announcement/revoke",
            "/api/announcement/delete",
            "/api/announcement/stats"
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthenticationFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // 检查是否是公开路径
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 检查会话
        HttpSession session = httpRequest.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            logger.warn("Unauthorized access attempt to: {}", path);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            JsonUtil.writeJson(httpResponse, ApiResponse.unauthorized("请先登录"));
            return;
        }

        // 获取用户信息
        User user = (User) session.getAttribute("user");
        
        // 检查是否需要管理员权限
        if (isAdminPath(path)) {
            if (user.getRole() != User.Role.ADMIN) {
                logger.warn("Forbidden access attempt by {} to admin path: {}", user.getUsername(), path);
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                JsonUtil.writeJson(httpResponse, ApiResponse.forbidden("无权限访问此接口"));
                return;
            }
        }

        // 将用户信息添加到请求属性中
        httpRequest.setAttribute("currentUser", user);

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.equals(publicPath) || path.startsWith(publicPath + "/")) {
                return true;
            }
        }
        return false;
    }

    private boolean isAdminPath(String path) {
        for (String adminPath : ADMIN_PATHS) {
            if (path.equals(adminPath) || path.startsWith(adminPath + "/")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void destroy() {
        logger.info("AuthenticationFilter destroyed");
    }
}
