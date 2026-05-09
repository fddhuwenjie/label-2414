package com.smartcommunity.listener;

import com.smartcommunity.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 会话监听器
 * Session Listener
 */
public class SessionListener implements HttpSessionListener {
    private static final Logger logger = LoggerFactory.getLogger(SessionListener.class);
    private static final AtomicInteger activeSessions = new AtomicInteger(0);

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        int count = activeSessions.incrementAndGet();
        logger.debug("Session created: {}, Active sessions: {}", se.getSession().getId(), count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        int count = activeSessions.decrementAndGet();
        
        // 获取用户信息用于日志
        User user = (User) se.getSession().getAttribute("user");
        if (user != null) {
            logger.info("User session destroyed: {} ({}), Active sessions: {}", 
                    user.getUsername(), se.getSession().getId(), count);
        } else {
            logger.debug("Session destroyed: {}, Active sessions: {}", 
                    se.getSession().getId(), count);
        }
    }

    /**
     * 获取当前活跃会话数
     */
    public static int getActiveSessionCount() {
        return activeSessions.get();
    }
}
