package com.smartcommunity.listener;

import com.smartcommunity.util.DatabaseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * 应用生命周期监听器
 * Application Lifecycle Listener
 */
public class ApplicationListener implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(ApplicationListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("========================================");
        logger.info("Smart Community Service Platform Starting...");
        logger.info("========================================");

        // 初始化数据库连接池（延迟检查，不阻塞启动）
        new Thread(() -> {
            try {
                Thread.sleep(5000); // 等待数据库完全就绪
                if (DatabaseUtil.isHealthy()) {
                    logger.info("Database connection verified successfully");
                } else {
                    logger.warn("Database connection check failed, will retry on first request");
                }
            } catch (Exception e) {
                logger.warn("Database health check error: {}", e.getMessage());
            }
        }).start();

        logger.info("Application started successfully");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("========================================");
        logger.info("Smart Community Service Platform Shutting Down...");
        logger.info("========================================");

        // 关闭数据库连接池
        try {
            DatabaseUtil.closeDataSource();
            logger.info("Database connection pool closed");
        } catch (Exception e) {
            logger.error("Error closing database connection pool", e);
        }

        logger.info("Application stopped");
    }
}
