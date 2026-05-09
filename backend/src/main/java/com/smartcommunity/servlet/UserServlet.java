package com.smartcommunity.servlet;

import com.smartcommunity.dao.UserDao;
import com.smartcommunity.model.ApiResponse;
import com.smartcommunity.model.User;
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
 * 用户Servlet
 * User Servlet
 */
public class UserServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(UserServlet.class);
    private UserDao userDao;

    @Override
    public void init() throws ServletException {
        userDao = new UserDao();
        logger.info("UserServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/profile".equals(pathInfo)) {
            handleGetProfile(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || "/profile".equals(pathInfo)) {
            handleUpdateProfile(request, response);
        } else {
            JsonUtil.writeJson(response, ApiResponse.notFound("接口不存在"));
        }
    }

    /**
     * 获取用户信息
     */
    private void handleGetProfile(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User currentUser = (User) request.getAttribute("currentUser");
        if (currentUser != null) {
            JsonUtil.writeJson(response, ApiResponse.success(currentUser));
        } else {
            JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
        }
    }

    /**
     * 更新用户信息
     */
    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            User currentUser = (User) request.getAttribute("currentUser");
            if (currentUser == null) {
                JsonUtil.writeJson(response, ApiResponse.unauthorized("请先登录"));
                return;
            }

            // 读取更新数据
            Map<String, Object> updateData = JsonUtil.readJson(request, HashMap.class);

            // 获取完整用户信息
            User user = userDao.findById(currentUser.getId());
            if (user == null) {
                JsonUtil.writeJson(response, ApiResponse.notFound("用户不存在"));
                return;
            }

            // 更新允许修改的字段
            if (updateData.containsKey("email")) {
                user.setEmail((String) updateData.get("email"));
            }
            if (updateData.containsKey("phone")) {
                user.setPhone((String) updateData.get("phone"));
            }
            if (updateData.containsKey("realName")) {
                user.setRealName((String) updateData.get("realName"));
            }
            if (updateData.containsKey("address")) {
                user.setAddress((String) updateData.get("address"));
            }
            if (updateData.containsKey("avatar")) {
                user.setAvatar((String) updateData.get("avatar"));
            }

            // 服务商特有字段
            if (user.getRole() == User.Role.PROVIDER) {
                if (updateData.containsKey("companyName")) {
                    user.setCompanyName((String) updateData.get("companyName"));
                }
                if (updateData.containsKey("serviceType")) {
                    user.setServiceType((String) updateData.get("serviceType"));
                }
            }

            // 保存更新
            boolean success = userDao.update(user);
            if (success) {
                user.setPassword(null);
                
                // 更新会话中的用户信息
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.setAttribute("user", user);
                }
                
                logger.info("User profile updated: {}", user.getUsername());
                JsonUtil.writeJson(response, ApiResponse.success("更新成功", user));
            } else {
                JsonUtil.writeJson(response, ApiResponse.error("更新失败"));
            }
        } catch (Exception e) {
            logger.error("Update profile error", e);
            JsonUtil.writeJson(response, ApiResponse.error("更新失败，请稍后重试"));
        }
    }
}
