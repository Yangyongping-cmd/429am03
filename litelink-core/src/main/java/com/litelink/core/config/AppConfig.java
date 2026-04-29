package com.litelink.core.config;

import com.litelink.core.constant.AppConstants;
import com.litelink.core.util.StringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.util.Properties;

/**
 * 应用配置管理类
 * 单例模式，管理应用的所有配置项
 */
public class AppConfig {

    private static final Logger logger = LogManager.getLogger(AppConfig.class);
    private static volatile AppConfig instance;

    private final Properties properties;
    private final String configFilePath;

    // 配置项常量
    private static final String KEY_DEVICE_NAME = "device.name";
    private static final String KEY_TRANSFER_PORT = "transfer.port";
    private static final String KEY_DISCOVERY_PORT = "discovery.port";
    private static final String KEY_MAX_CLIPBOARD_HISTORY = "clipboard.history.max";
    private static final String KEY_MAX_FAVORITES = "favorites.max";
    private static final String KEY_AUTO_START = "auto.start";
    private static final String KEY_MINIMIZE_TO_TRAY = "minimize.tray";
    private static final String KEY_THEME = "theme";
    private static final String KEY_VERIFICATION_CODE = "verification.code";

    private AppConfig() {
        this.properties = new Properties();
        this.configFilePath = getConfigFilePath();
        loadConfig();
        setDefaultValues();
    }

    /**
     * 获取单例实例
     */
    public static AppConfig getInstance() {
        if (instance == null) {
            synchronized (AppConfig.class) {
                if (instance == null) {
                    instance = new AppConfig();
                }
            }
        }
        return instance;
    }

    /**
     * 加载配置文件
     */
    private void loadConfig() {
        File configFile = new File(configFilePath);
        if (configFile.exists()) {
            try (InputStream inputStream = new FileInputStream(configFile)) {
                properties.load(inputStream);
                logger.info("配置文件已加载: {}", configFilePath);
            } catch (IOException e) {
                logger.error("加载配置文件失败: {}", e.getMessage());
            }
        } else {
            logger.info("配置文件不存在，将使用默认值: {}", configFilePath);
        }
    }

    /**
     * 设置默认值
     */
    private void setDefaultValues() {
        if (!properties.containsKey(KEY_DEVICE_NAME)) {
            properties.setProperty(KEY_DEVICE_NAME, getDefaultDeviceName());
        }
        if (!properties.containsKey(KEY_TRANSFER_PORT)) {
            properties.setProperty(KEY_TRANSFER_PORT, String.valueOf(AppConstants.DEFAULT_PORT));
        }
        if (!properties.containsKey(KEY_DISCOVERY_PORT)) {
            properties.setProperty(KEY_DISCOVERY_PORT, String.valueOf(AppConstants.DISCOVERY_PORT));
        }
        if (!properties.containsKey(KEY_MAX_CLIPBOARD_HISTORY)) {
            properties.setProperty(KEY_MAX_CLIPBOARD_HISTORY, String.valueOf(AppConstants.MAX_CLIPBOARD_HISTORY));
        }
        if (!properties.containsKey(KEY_MAX_FAVORITES)) {
            properties.setProperty(KEY_MAX_FAVORITES, String.valueOf(AppConstants.MAX_FAVORITES));
        }
        if (!properties.containsKey(KEY_AUTO_START)) {
            properties.setProperty(KEY_AUTO_START, "false");
        }
        if (!properties.containsKey(KEY_MINIMIZE_TO_TRAY)) {
            properties.setProperty(KEY_MINIMIZE_TO_TRAY, "true");
        }
        if (!properties.containsKey(KEY_THEME)) {
            properties.setProperty(KEY_THEME, "light");
        }
        if (!properties.containsKey(KEY_VERIFICATION_CODE)) {
            // 默认验证码：基于设备名称的简单哈希
            String defaultCode = generateDefaultVerificationCode();
            properties.setProperty(KEY_VERIFICATION_CODE, defaultCode);
        }
    }

    /**
     * 生成默认验证码
     */
    private String generateDefaultVerificationCode() {
        String deviceName = getDefaultDeviceName();
        long timestamp = System.currentTimeMillis() / (1000 * 60 * 60 * 24); // 按天变化
        return StringUtil.md5(deviceName + "_" + timestamp).substring(0, 8).toUpperCase();
    }

    /**
     * 获取默认设备名称
     */
    private String getDefaultDeviceName() {
        String hostName = System.getenv("COMPUTERNAME");
        if (hostName == null) {
            hostName = System.getenv("HOSTNAME");
        }
        if (hostName == null) {
            hostName = "LiteLink-Device";
        }
        return hostName;
    }

    /**
     * 获取配置文件路径
     */
    private String getConfigFilePath() {
        String appDataDir = getAppDataDirectory();
        return appDataDir + AppConstants.FILE_SEPARATOR + AppConstants.CONFIG_FILE;
    }

    /**
     * 获取应用数据目录
     */
    public String getAppDataDirectory() {
        String appDataDir;
        if (AppConstants.IS_WINDOWS) {
            appDataDir = System.getenv("APPDATA");
            if (appDataDir == null) {
                appDataDir = AppConstants.USER_HOME + AppConstants.FILE_SEPARATOR + "AppData" + AppConstants.FILE_SEPARATOR + "Roaming";
            }
        } else if (AppConstants.IS_MAC) {
            appDataDir = AppConstants.USER_HOME + AppConstants.FILE_SEPARATOR + "Library" + AppConstants.FILE_SEPARATOR + "Application Support";
        } else {
            appDataDir = AppConstants.USER_HOME;
        }
        String fullPath = appDataDir + AppConstants.FILE_SEPARATOR + AppConstants.APP_DATA_DIR;

        // 确保目录存在
        File dir = new File(fullPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return fullPath;
    }

    /**
     * 保存配置到文件
     */
    public void saveConfig() {
        File configFile = new File(configFilePath);
        try (OutputStream outputStream = new FileOutputStream(configFile)) {
            properties.store(outputStream, "LiteLink Configuration - " + java.time.LocalDateTime.now());
            logger.info("配置文件已保存: {}", configFilePath);
        } catch (IOException e) {
            logger.error("保存配置文件失败: {}", e.getMessage());
        }
    }

    // Getter 和 Setter 方法

    public String getDeviceName() {
        return properties.getProperty(KEY_DEVICE_NAME);
    }

    public void setDeviceName(String deviceName) {
        properties.setProperty(KEY_DEVICE_NAME, deviceName);
    }

    public int getTransferPort() {
        return Integer.parseInt(properties.getProperty(KEY_TRANSFER_PORT));
    }

    public void setTransferPort(int port) {
        properties.setProperty(KEY_TRANSFER_PORT, String.valueOf(port));
    }

    public int getDiscoveryPort() {
        return Integer.parseInt(properties.getProperty(KEY_DISCOVERY_PORT));
    }

    public void setDiscoveryPort(int port) {
        properties.setProperty(KEY_DISCOVERY_PORT, String.valueOf(port));
    }

    public int getMaxClipboardHistory() {
        return Integer.parseInt(properties.getProperty(KEY_MAX_CLIPBOARD_HISTORY));
    }

    public void setMaxClipboardHistory(int max) {
        properties.setProperty(KEY_MAX_CLIPBOARD_HISTORY, String.valueOf(max));
    }

    public int getMaxFavorites() {
        return Integer.parseInt(properties.getProperty(KEY_MAX_FAVORITES));
    }

    public void setMaxFavorites(int max) {
        properties.setProperty(KEY_MAX_FAVORITES, String.valueOf(max));
    }

    public boolean isAutoStart() {
        return Boolean.parseBoolean(properties.getProperty(KEY_AUTO_START));
    }

    public void setAutoStart(boolean autoStart) {
        properties.setProperty(KEY_AUTO_START, String.valueOf(autoStart));
    }

    public boolean isMinimizeToTray() {
        return Boolean.parseBoolean(properties.getProperty(KEY_MINIMIZE_TO_TRAY));
    }

    public void setMinimizeToTray(boolean minimize) {
        properties.setProperty(KEY_MINIMIZE_TO_TRAY, String.valueOf(minimize));
    }

    public String getTheme() {
        return properties.getProperty(KEY_THEME);
    }

    public void setTheme(String theme) {
        properties.setProperty(KEY_THEME, theme);
    }

    public String getVerificationCode() {
        return properties.getProperty(KEY_VERIFICATION_CODE);
    }

    public void setVerificationCode(String code) {
        if (code != null && !code.isEmpty()) {
            properties.setProperty(KEY_VERIFICATION_CODE, code.toUpperCase());
        }
    }

    /**
     * 获取配置属性
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * 获取配置属性，带默认值
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 设置配置属性
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }
}
