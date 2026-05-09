package com.smartcommunity.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类
 * Database Utility with HikariCP Connection Pool
 */
public class DatabaseUtil {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseUtil.class);
    private static HikariDataSource dataSource;

    static {
        initDataSource();
    }

    private static void initDataSource() {
        int maxRetries = 10;
        int retryDelayMs = 3000;
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                Properties props = new Properties();
                
                // Try to load from classpath
                InputStream is = DatabaseUtil.class.getClassLoader().getResourceAsStream("db.properties");
                if (is != null) {
                    props.load(is);
                    is.close();
                }

                // Override with environment variables if available (for Docker)
                String dbHost = System.getenv("DB_HOST");
                String dbPort = System.getenv("DB_PORT");
                String dbName = System.getenv("DB_NAME");
                String dbUser = System.getenv("DB_USER");
                String dbPassword = System.getenv("DB_PASSWORD");

                HikariConfig config = new HikariConfig();
                
                if (dbHost != null && dbName != null) {
                    // Use environment variables (Docker mode)
                    String url = String.format(
                        "jdbc:mysql://%s:%s/%s?useSSL=false&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true",
                        dbHost,
                        dbPort != null ? dbPort : "3306",
                        dbName
                    );
                    config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                    config.setJdbcUrl(url);
                    config.setUsername(dbUser != null ? dbUser : "root");
                    config.setPassword(dbPassword != null ? dbPassword : "");
                    logger.info("Using Docker database configuration: {}", dbHost);
                } else {
                    // Use properties file (local mode)
                    config.setDriverClassName(props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
                    config.setJdbcUrl(props.getProperty("db.url"));
                    config.setUsername(props.getProperty("db.username"));
                    config.setPassword(props.getProperty("db.password"));
                    logger.info("Using local database configuration");
                }

                // Connection pool settings
                config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minimumIdle", "2")));
                config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maximumPoolSize", "10")));
                config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "30000")));
                config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "600000")));
                config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));
                config.setInitializationFailTimeout(-1); // Don't fail on init

                // Additional settings
                config.addDataSourceProperty("cachePrepStmts", "true");
                config.addDataSourceProperty("prepStmtCacheSize", "250");
                config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

                dataSource = new HikariDataSource(config);
                logger.info("Database connection pool initialized successfully");
                return; // Success, exit retry loop
                
            } catch (Exception e) {
                logger.warn("Database connection attempt {} of {} failed: {}", attempt, maxRetries, e.getMessage());
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Interrupted while waiting to retry database connection", ie);
                    }
                } else {
                    logger.error("Failed to initialize database connection pool after {} attempts", maxRetries);
                    throw new RuntimeException("Failed to initialize database connection pool", e);
                }
            }
        }
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * 关闭连接池
     */
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed");
        }
    }

    /**
     * 检查连接池状态
     */
    public static boolean isHealthy() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            logger.error("Database health check failed", e);
            return false;
        }
    }
}
