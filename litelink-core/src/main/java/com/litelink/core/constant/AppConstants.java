package com.litelink.core.constant;

/**
 * 应用常量定义
 */
public final class AppConstants {

    /**
     * 应用名称
     */
    public static final String APP_NAME = "LiteLink";

    /**
     * 应用版本
     */
    public static final String APP_VERSION = "1.0.0";

    /**
     * 默认端口
     */
    public static final int DEFAULT_PORT = 9999;

    /**
     * 发现端口
     */
    public static final int DISCOVERY_PORT = 9998;

    /**
     * 缓冲区大小
     */
    public static final int BUFFER_SIZE = 8192;

    /**
     * 最大文件大小 (1GB)
     */
    public static final long MAX_FILE_SIZE = 1073741824L;

    /**
     * 连接超时时间 (毫秒)
     */
    public static final int CONNECTION_TIMEOUT = 5000;

    /**
     * 发现超时时间 (毫秒)
     */
    public static final int DISCOVERY_TIMEOUT = 3000;

    /**
     * 剪贴板历史最大数量
     */
    public static final int MAX_CLIPBOARD_HISTORY = 100;

    /**
     * 收藏最大数量
     */
    public static final int MAX_FAVORITES = 500;

    /**
     * 配置文件名称
     */
    public static final String CONFIG_FILE = "litelink.properties";

    /**
     * 数据库文件名称
     */
    public static final String DB_FILE = "litelink.db";

    /**
     * 日志目录
     */
    public static final String LOG_DIR = "logs";

    /**
     * 临时目录
     */
    public static final String TEMP_DIR = "temp";

    /**
     * 传输目录
     */
    public static final String TRANSFER_DIR = "transfers";

    /**
     * 应用数据目录
     */
    public static final String APP_DATA_DIR = ".litelink";

    /**
     * 传输协议版本
     */
    public static final String PROTOCOL_VERSION = "1.0";

    /**
     * 消息分隔符
     */
    public static final String MESSAGE_SEPARATOR = "|";

    /**
     * 文件分隔符
     */
    public static final String FILE_SEPARATOR = System.getProperty("file.separator");

    /**
     * 换行符
     */
    public static final String LINE_SEPARATOR = System.getProperty("line.separator");

    /**
     * 用户主目录
     */
    public static final String USER_HOME = System.getProperty("user.home");

    /**
     * 工作目录
     */
    public static final String WORK_DIR = System.getProperty("user.dir");

    /**
     * 操作系统名称
     */
    public static final String OS_NAME = System.getProperty("os.name").toLowerCase();

    /**
     * 是否Windows系统
     */
    public static final boolean IS_WINDOWS = OS_NAME.contains("windows");

    /**
     * 是否Mac系统
     */
    public static final boolean IS_MAC = OS_NAME.contains("mac");

    /**
     * 是否Linux系统
     */
    public static final boolean IS_LINUX = OS_NAME.contains("linux");

    private AppConstants() {
        // 私有构造函数，防止实例化
    }
}
