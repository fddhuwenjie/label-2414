package com.smartcommunity.service;

import com.smartcommunity.dao.UserDao;
import com.smartcommunity.model.User;
import com.smartcommunity.util.PasswordUtil;
import com.smartcommunity.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务类
 * Authentication Service
 */
public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UserDao userDao;

    public AuthService() {
        this.userDao = new UserDao();
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        // 参数验证
        if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
            result.put("success", false);
            result.put("message", "用户名和密码不能为空");
            return result;
        }

        // 查找用户
        User user = userDao.findByUsername(username);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            logger.warn("Login failed: user not found - {}", username);
            return result;
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "账号已被禁用，请联系管理员");
            logger.warn("Login failed: user disabled - {}", username);
            return result;
        }

        // 验证密码
        if (!PasswordUtil.verify(password, user.getPassword())) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            logger.warn("Login failed: wrong password - {}", username);
            return result;
        }

        // 更新最后登录时间
        userDao.updateLastLoginTime(user.getId());

        // 清除密码后返回
        user.setPassword(null);
        result.put("success", true);
        result.put("message", "登录成功");
        result.put("user", user);
        logger.info("User logged in successfully: {}", username);

        return result;
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    public Map<String, Object> register(User user) {
        Map<String, Object> result = new HashMap<>();

        // 参数验证
        if (!ValidationUtil.isValidUsername(user.getUsername())) {
            result.put("success", false);
            result.put("message", "用户名格式不正确（3-20位字母、数字、下划线）");
            return result;
        }

        if (!ValidationUtil.isValidPassword(user.getPassword())) {
            result.put("success", false);
            result.put("message", "密码格式不正确（6-20位）");
            return result;
        }

        if (!ValidationUtil.isValidEmail(user.getEmail())) {
            result.put("success", false);
            result.put("message", "邮箱格式不正确");
            return result;
        }

        if (!ValidationUtil.isValidPhone(user.getPhone())) {
            result.put("success", false);
            result.put("message", "手机号格式不正确");
            return result;
        }

        // 检查用户名是否已存在
        if (userDao.existsByUsername(user.getUsername())) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return result;
        }

        // 检查邮箱是否已存在
        if (ValidationUtil.isNotEmpty(user.getEmail()) && userDao.existsByEmail(user.getEmail())) {
            result.put("success", false);
            result.put("message", "邮箱已被注册");
            return result;
        }

        // 物业管理员注册限制：需要审核
        if (user.getRole() == User.Role.ADMIN) {
            // 物业管理员注册后默认为待审核状态
            user.setStatus(0);
            logger.info("Admin registration requires approval: {}", user.getUsername());
        }

        // 服务商必须填写公司信息
        if (user.getRole() == User.Role.PROVIDER) {
            if (ValidationUtil.isEmpty(user.getCompanyName())) {
                result.put("success", false);
                result.put("message", "服务商必须填写公司名称");
                return result;
            }
            if (ValidationUtil.isEmpty(user.getServiceType())) {
                result.put("success", false);
                result.put("message", "服务商必须填写服务类型");
                return result;
            }
        }

        // 加密密码
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));

        // 仅在非管理员角色时设置为启用状态，管理员保持待审核状态(status=0)
        if (user.getRole() != User.Role.ADMIN) {
            user.setStatus(1);
        }

        // 创建用户
        User createdUser = userDao.create(user);
        if (createdUser != null) {
            createdUser.setPassword(null);
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("user", createdUser);
            logger.info("User registered successfully: {}", user.getUsername());
        } else {
            result.put("success", false);
            result.put("message", "注册失败，请稍后重试");
            logger.error("User registration failed: {}", user.getUsername());
        }

        return result;
    }

    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Long userId) {
        User user = userDao.findById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
