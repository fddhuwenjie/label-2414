package com.smartcommunity.servlet;

import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
import com.smartcommunity.service.AuthService;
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

/**
 * 认证Servlet
 * Authentication Servlet
 */
public class AuthServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AuthServlet.class);
    private AuthService authService;

    @Override
    public void init() throws ServletException {
        authService = new AuthService();
        logger.info("AuthServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null) {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
            return;
        }

        switch (pathInfo) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register":
                handleRegister(request, response);
                break;
            case "/logout":
                handleLogout(request, response);
                break;
            default:
                JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if ("/check".equals(pathInfo)) {
            handleCheckLogin(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    /**
     * 处理登录请求
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // 读取请求体
            Map<String, String> loginData = JsonUtil.readJson(request, HashMap.class);
            String username = loginData.get("username");
            String password = loginData.get("password");

            // 调用服务层登录
            Map<String, Object> result = authService.login(username, password);

            if ((Boolean) result.get("success")) {
                User user = (User) result.get("user");
                
                // 创建会话
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());
                session.setMaxInactiveInterval(30 * 60); // 30分钟

                logger.info("User logged in: {} (Session: {})", username, session.getId());
                
                JsonUtil.writeJson(response, ApiResponse.success("登录成功", user));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (Exception e) {
            logger.error("Login error", e);
            JsonUtil.writeJson(response, ApiResponse.error("登录失败，请稍后重试"));
        }
    }

    /**
     * 处理注册请求
     */
    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // 读取请求体
            Map<String, Object> registerData = JsonUtil.readJson(request, HashMap.class);
            
            // 构建用户对象
            User user = new User();
            user.setUsername((String) registerData.get("username"));
            user.setPassword((String) registerData.get("password"));
            user.setEmail((String) registerData.get("email"));
            user.setPhone((String) registerData.get("phone"));
            user.setRealName((String) registerData.get("realName"));
            user.setAddress((String) registerData.get("address"));
            
            // 解析角色
            String roleStr = (String) registerData.get("role");
            if (roleStr != null) {
                try {
                    user.setRole(User.Role.valueOf(roleStr.toUpperCase()));
                } catch (IllegalArgumentException e) {
                    JsonUtil.writeJson(response, ApiResponse.badRequest("无效的角色类型"));
                    return;
                }
            } else {
                user.setRole(User.Role.RESIDENT);
            }

            // 服务商特有字段
            if (user.getRole() == User.Role.PROVIDER) {
                user.setCompanyName((String) registerData.get("companyName"));
                user.setServiceType((String) registerData.get("serviceType"));
            }

            // 调用服务层注册
            Map<String, Object> result = authService.register(user);

            if ((Boolean) result.get("success")) {
                User createdUser = (User) result.get("user");
                JsonUtil.writeJson(response, ApiResponse.success("注册成功", createdUser));
            } else {
                JsonUtil.writeJson(response, ApiResponse.badRequest((String) result.get("message")));
            }
        } catch (Exception e) {
            logger.error("Register error", e);
            JsonUtil.writeJson(response, ApiResponse.error("注册失败，请稍后重试"));
        }
    }

    /**
     * 处理登出请求
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user != null) {
                logger.info("User logged out: {}", user.getUsername());
            }
            session.invalidate();
        }
        JsonUtil.writeJson(response, ApiResponse.success("登出成功", null));
    }

    /**
     * 检查登录状态
     */
    private void handleCheckLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            // 刷新用户信息
            User freshUser = authService.getUserById(user.getId());
            if (freshUser != null) {
                session.setAttribute("user", freshUser);
                JsonUtil.writeJson(response, ApiResponse.success("已登录", freshUser));
            } else {
                session.invalidate();
                JsonUtil.writeJson(response, ApiResponse.unauthorized("用户不存在"));
            }
        } else {
            JsonUtil.writeJson(response, ApiResponse.unauthorized("未登录"));
        }
    }
}
