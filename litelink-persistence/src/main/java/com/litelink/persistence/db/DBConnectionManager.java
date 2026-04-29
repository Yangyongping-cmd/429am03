package com.litelink.persistence.db;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库连接管理器
 * 单例模式，管理SQLite数据库连接
 */
public class DBConnectionManager {

    private static final Logger logger = LogManager.getLogger(DBConnectionManager.class);
    private static volatile DBConnectionManager instance;

    private static final String DB_DRIVER = "org.sqlite.JDBC";
    private Connection connection;
    private String dbFilePath;

    private DBConnectionManager() {
        try {
            // 加载驱动
            Class.forName(DB_DRIVER);
            // 初始化数据库路径
            initDBPath();
            // 初始化数据库
            initDatabase();
        } catch (ClassNotFoundException e) {
            logger.error("加载SQLite驱动失败: {}", e.getMessage());
            throw new RuntimeException("无法加载SQLite驱动", e);
        }
    }

    /**
     * 获取单例实例
     */
    public static DBConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DBConnectionManager.class) {
                if (instance == null) {
                    instance = new DBConnectionManager();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化数据库路径
     */
    private void initDBPath() {
        String appDataDir = AppConfig.getInstance().getAppDataDirectory();
        this.dbFilePath = appDataDir + AppConstants.FILE_SEPARATOR + AppConstants.DB_FILE;
        logger.info("数据库路径: {}", dbFilePath);
    }

    /**
     * 初始化数据库
     */
    private void initDatabase() {
        try {
            // 第一次连接时自动创建数据库文件
            getConnection();
            // 执行初始化SQL
            executeInitSQL();
            logger.info("数据库初始化完成");
        } catch (SQLException e) {
            logger.error("数据库初始化失败: {}", e.getMessage());
            throw new RuntimeException("数据库初始化失败", e);
        }
    }

    /**
     * 获取数据库连接
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:sqlite:" + dbFilePath;
            connection = DriverManager.getConnection(url);
            // 启用外键约束
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
            logger.debug("数据库连接已创建");
        }
        return connection;
    }

    /**
     * 关闭数据库连接
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                logger.info("数据库连接已关闭");
            }
        } catch (SQLException e) {
            logger.error("关闭数据库连接失败: {}", e.getMessage());
        }
    }

    /**
     * 执行初始化SQL
     */
    private void executeInitSQL() throws SQLException {
        try (Statement stmt = getConnection().createStatement()) {
            // 创建剪贴板历史表
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS clipboard_history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "content TEXT NOT NULL," +
                    "content_type TEXT DEFAULT 'TEXT'," +
                    "source TEXT," +
                    "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "last_use_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "use_count INTEGER DEFAULT 0," +
                    "is_favorite INTEGER DEFAULT 0" +
                    ")");

            // 创建收藏表
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS favorites (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT," +
                    "content TEXT NOT NULL," +
                    "content_type TEXT DEFAULT 'TEXT'," +
                    "category TEXT DEFAULT 'default'," +
                    "tags TEXT," +
                    "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "use_count INTEGER DEFAULT 0" +
                    ")");

            // 创建传输记录表
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS transfer_history (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "transfer_id TEXT NOT NULL UNIQUE," +
                    "type TEXT NOT NULL," +
                    "direction TEXT NOT NULL," +
                    "device_name TEXT," +
                    "device_ip TEXT," +
                    "file_name TEXT," +
                    "file_path TEXT," +
                    "file_size INTEGER," +
                    "status TEXT DEFAULT 'PENDING'," +
                    "progress INTEGER DEFAULT 0," +
                    "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "complete_time TIMESTAMP" +
                    ")");

            // 创建系统配置表
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS system_config (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "config_key TEXT NOT NULL UNIQUE," +
                    "config_value TEXT," +
                    "description TEXT," +
                    "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            // 创建索引以提高查询性能
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_clipboard_create_time ON clipboard_history(create_time)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_clipboard_is_favorite ON clipboard_history(is_favorite)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_favorites_category ON favorites(category)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transfer_create_time ON transfer_history(create_time)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transfer_transfer_id ON transfer_history(transfer_id)");

            logger.debug("数据库表结构已初始化");
        }
    }

    /**
     * 获取数据库文件路径
     */
    public String getDbFilePath() {
        return dbFilePath;
    }

    /**
     * 测试数据库连接
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.error("数据库连接测试失败: {}", e.getMessage());
            return false;
        }
    }
}
