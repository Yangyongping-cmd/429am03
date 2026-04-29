package com.litelink.resource.cleaner;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import com.litelink.core.util.FileUtil;
import com.litelink.core.util.StringUtil;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 缓存清理器
 * 负责清理临时文件、缓存文件等
 */
public class CacheCleaner {

    private static final Logger logger = LogManager.getLogger(CacheCleaner.class);

    private final AppConfig config;

    // 清理监听器列表
    private final List<CleanListener> listeners = new ArrayList<>();

    // 常见的临时文件扩展名
    private static final String[] TEMP_EXTENSIONS = {
        ".tmp", ".temp", ".log", ".cache", ".bak", ".old",
        ".crdownload", ".part", ".td", ".download",
        "~$", ".~", ".swp", ".swo"
    };

    // 临时目录名称
    private static final String[] TEMP_DIR_NAMES = {
        "temp", "tmp", "cache", "Cache", "logs", "Logs", "thumbnails"
    };

    public CacheCleaner() {
        this.config = AppConfig.getInstance();
    }

    /**
     * 缓存类型枚举
     */
    public enum CacheType {
        /**
         * 系统临时文件
         */
        SYSTEM_TEMP("系统临时文件", true),
        /**
         * 应用临时文件
         */
        APP_TEMP("应用临时文件", true),
        /**
         * 浏览器缓存
         */
        BROWSER_CACHE("浏览器缓存", false),
        /**
         * 系统日志文件
         */
        SYSTEM_LOGS("系统日志文件", true),
        /**
         * 应用日志文件
         */
        APP_LOGS("应用日志文件", true),
        /**
         * 缩略图缓存
         */
        THUMBNAIL_CACHE("缩略图缓存", false),
        /**
         * 下载临时文件
         * 注意：标记为不安全，因为下载文件夹可能包含用户重要文件
         */
        DOWNLOAD_TEMP("下载临时文件", false),
        /**
         * 回收站
         */
        RECYCLE_BIN("回收站", false);

        private final String displayName;
        private final boolean safeToClean;

        CacheType(String displayName, boolean safeToClean) {
            this.displayName = displayName;
            this.safeToClean = safeToClean;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isSafeToClean() {
            return safeToClean;
        }
    }

    /**
     * 缓存信息
     */
    public static class CacheInfo {
        private CacheType type;
        private String path;
        private long size;
        private int fileCount;

        public CacheInfo(CacheType type, String path, long size, int fileCount) {
            this.type = type;
            this.path = path;
            this.size = size;
            this.fileCount = fileCount;
        }

        public CacheType getType() {
            return type;
        }

        public String getPath() {
            return path;
        }

        public long getSize() {
            return size;
        }

        public int getFileCount() {
            return fileCount;
        }

        public String getFormattedSize() {
            return StringUtil.formatFileSize(size);
        }
    }

    /**
     * 清理结果
     */
    public static class CleanResult {
        private CacheType type;
        private boolean success;
        private long cleanedSize;
        private int cleanedCount;
        private String message;

        public CleanResult(CacheType type, boolean success, long cleanedSize, int cleanedCount, String message) {
            this.type = type;
            this.success = success;
            this.cleanedSize = cleanedSize;
            this.cleanedCount = cleanedCount;
            this.message = message;
        }

        public CacheType getType() {
            return type;
        }

        public boolean isSuccess() {
            return success;
        }

        public long getCleanedSize() {
            return cleanedSize;
        }

        public int getCleanedCount() {
            return cleanedCount;
        }

        public String getMessage() {
            return message;
        }

        public String getFormattedSize() {
            return StringUtil.formatFileSize(cleanedSize);
        }
    }

    /**
     * 扫描所有缓存类型
     */
    public List<CacheInfo> scanAllCaches() {
        List<CacheInfo> cacheInfos = new ArrayList<>();

        for (CacheType type : CacheType.values()) {
            try {
                CacheInfo info = scanCache(type);
                if (info != null) {
                    cacheInfos.add(info);
                }
            } catch (Exception e) {
                logger.warn("扫描缓存 {} 失败: {}", type.getDisplayName(), e.getMessage());
            }
        }

        return cacheInfos;
    }

    /**
     * 扫描指定类型的缓存
     */
    public CacheInfo scanCache(CacheType type) {
        List<String> paths = getCachePaths(type);
        long totalSize = 0;
        int totalCount = 0;
        String mainPath = null;

        for (String path : paths) {
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                if (mainPath == null) {
                    mainPath = path;
                }
                totalSize += FileUtil.getDirectorySize(path);
                List<File> files = FileUtil.listFiles(path, true);
                totalCount += files.size();
            }
        }

        if (mainPath == null && !paths.isEmpty()) {
            mainPath = paths.get(0);
        }

        return new CacheInfo(type, mainPath, totalSize, totalCount);
    }

    /**
     * 清理指定类型的缓存
     */
    public CleanResult cleanCache(CacheType type) {
        List<String> paths = getCachePaths(type);
        long cleanedSize = 0;
        int cleanedCount = 0;

        // 通知开始清理
        notifyCleanStart(type);

        for (String path : paths) {
            try {
                File dir = new File(path);
                if (dir.exists() && dir.isDirectory()) {
                    // 根据类型选择清理策略
                    boolean success;
                    if (type.isSafeToClean()) {
                        // 安全的缓存类型，可以完整清理
                        long size = FileUtil.getDirectorySize(path);
                        int count = FileUtil.listFiles(path, true).size();
                        success = cleanDirectory(dir);
                        if (success) {
                            cleanedSize += size;
                            cleanedCount += count;
                            logger.info("已清理缓存: {} ({})", path, StringUtil.formatFileSize(size));
                        }
                    } else {
                        // 不安全的缓存类型，只清理临时文件
                        success = cleanDirectorySafe(dir);
                        // 这里无法精确统计清理大小，因为只清理了部分文件
                        logger.info("已安全清理目录（仅临时文件）: {}", path);
                    }
                }
            } catch (Exception e) {
                logger.warn("清理缓存 {} 失败: {}", path, e.getMessage());
            }
        }

        CleanResult result = new CleanResult(
                type,
                cleanedCount > 0 || !type.isSafeToClean(),
                cleanedSize,
                cleanedCount,
                cleanedCount > 0 ? "清理成功" : (type.isSafeToClean() ? "没有可清理的文件" : "安全清理完成")
        );

        // 通知清理完成
        notifyCleanComplete(result);

        return result;
    }

    /**
     * 清理多个缓存类型
     */
    public List<CleanResult> cleanCaches(List<CacheType> types) {
        List<CleanResult> results = new ArrayList<>();
        for (CacheType type : types) {
            CleanResult result = cleanCache(type);
            results.add(result);
        }
        return results;
    }

    /**
     * 清理所有安全的缓存
     */
    public List<CleanResult> cleanSafeCaches() {
        List<CacheType> safeTypes = new ArrayList<>();
        for (CacheType type : CacheType.values()) {
            if (type.isSafeToClean()) {
                safeTypes.add(type);
            }
        }
        return cleanCaches(safeTypes);
    }

    /**
     * 获取缓存路径
     */
    private List<String> getCachePaths(CacheType type) {
        List<String> paths = new ArrayList<>();
        String userHome = AppConstants.USER_HOME;
        String tempDir = FileUtil.getTempDirectory();

        switch (type) {
            case SYSTEM_TEMP:
                paths.add(tempDir);
                break;
            case APP_TEMP:
                String appTemp = config.getAppDataDirectory() + AppConstants.FILE_SEPARATOR + AppConstants.TEMP_DIR;
                paths.add(appTemp);
                break;
            case BROWSER_CACHE:
                if (AppConstants.IS_WINDOWS) {
                    // Chrome
                    paths.add(userHome + "\\AppData\\Local\\Google\\Chrome\\User Data\\Default\\Cache");
                    paths.add(userHome + "\\AppData\\Local\\Google\\Chrome\\User Data\\Default\\Code Cache");
                    // Edge
                    paths.add(userHome + "\\AppData\\Local\\Microsoft\\Edge\\User Data\\Default\\Cache");
                    // Firefox
                    paths.add(userHome + "\\AppData\\Local\\Mozilla\\Firefox\\Profiles");
                } else if (AppConstants.IS_MAC) {
                    paths.add(userHome + "/Library/Caches/Google/Chrome");
                    paths.add(userHome + "/Library/Caches/Firefox");
                    paths.add(userHome + "/Library/Caches/com.apple.Safari");
                } else if (AppConstants.IS_LINUX) {
                    paths.add(userHome + "/.cache/google-chrome");
                    paths.add(userHome + "/.cache/mozilla");
                }
                break;
            case SYSTEM_LOGS:
                if (AppConstants.IS_WINDOWS) {
                    paths.add(System.getenv("SystemRoot") + "\\Logs");
                    paths.add(System.getenv("SystemRoot") + "\\System32\\LogFiles");
                } else if (AppConstants.IS_MAC || AppConstants.IS_LINUX) {
                    paths.add("/var/log");
                    paths.add(userHome + "/Library/Logs");
                }
                break;
            case APP_LOGS:
                String appLogs = config.getAppDataDirectory() + AppConstants.FILE_SEPARATOR + AppConstants.LOG_DIR;
                paths.add(appLogs);
                break;
            case THUMBNAIL_CACHE:
                if (AppConstants.IS_WINDOWS) {
                    paths.add(userHome + "\\AppData\\Local\\Microsoft\\Windows\\Explorer");
                } else if (AppConstants.IS_MAC) {
                    paths.add(userHome + "/Library/Caches/com.apple.QuickLook.thumbnailcache");
                } else if (AppConstants.IS_LINUX) {
                    paths.add(userHome + "/.cache/thumbnails");
                }
                break;
            case DOWNLOAD_TEMP:
                if (AppConstants.IS_WINDOWS) {
                    paths.add(userHome + "\\Downloads");
                } else {
                    paths.add(userHome + "/Downloads");
                }
                break;
            case RECYCLE_BIN:
                if (AppConstants.IS_WINDOWS) {
                    paths.add(System.getenv("SystemRoot") + "\\$Recycle.Bin");
                }
                break;
        }

        return paths;
    }

    /**
     * 判断文件是否是临时文件（可安全清理）
     */
    private boolean isTempFile(File file) {
        if (file == null) {
            return false;
        }

        String name = file.getName().toLowerCase();

        // 检查临时扩展名
        for (String ext : TEMP_EXTENSIONS) {
            if (name.endsWith(ext.toLowerCase())) {
                return true;
            }
        }

        // 检查临时文件名模式
        if (name.startsWith("~") || name.startsWith("$") || name.endsWith("~")) {
            return true;
        }

        return false;
    }

    /**
     * 判断目录是否是临时目录（可安全清理）
     */
    private boolean isTempDirectory(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return false;
        }

        String name = dir.getName().toLowerCase();
        for (String tempName : TEMP_DIR_NAMES) {
            if (name.equals(tempName.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 清理目录（保留目录本身，只删除内容）
     * 此方法会删除所有内容，仅适用于已知的临时目录（如 SYSTEM_TEMP, APP_TEMP）
     */
    private boolean cleanDirectory(File dir) {
        if (!dir.exists() || !dir.isDirectory()) {
            return false;
        }

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return true;
        }

        boolean allDeleted = true;
        for (File file : files) {
            try {
                if (file.isDirectory()) {
                    FileUtils.deleteDirectory(file);
                    logger.debug("已删除目录: {}", file.getAbsolutePath());
                } else {
                    FileUtils.deleteQuietly(file);
                    logger.debug("已删除文件: {}", file.getAbsolutePath());
                }
            } catch (Exception e) {
                logger.warn("无法删除: {} - {}", file.getAbsolutePath(), e.getMessage());
                allDeleted = false;
            }
        }

        return allDeleted;
    }

    /**
     * 安全清理目录 - 只清理识别为临时文件的内容
     * 适用于可能包含用户重要文件的目录（如下载文件夹）
     */
    private boolean cleanDirectorySafe(File dir) {
        if (!dir.exists() || !dir.isDirectory()) {
            return false;
        }

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return true;
        }

        boolean allDeleted = true;
        for (File file : files) {
            try {
                if (file.isDirectory()) {
                    // 只清理临时子目录
                    if (isTempDirectory(file)) {
                        FileUtils.deleteDirectory(file);
                        logger.debug("已删除临时目录: {}", file.getAbsolutePath());
                    } else {
                        // 递归清理子目录中的临时文件
                        cleanDirectorySafe(file);
                    }
                } else {
                    // 只清理临时文件
                    if (isTempFile(file)) {
                        FileUtils.deleteQuietly(file);
                        logger.debug("已删除临时文件: {}", file.getAbsolutePath());
                    }
                }
            } catch (Exception e) {
                logger.warn("无法删除: {} - {}", file.getAbsolutePath(), e.getMessage());
                allDeleted = false;
            }
        }

        return allDeleted;
    }

    /**
     * 清理应用临时文件
     */
    public CleanResult cleanAppTemp() {
        return cleanCache(CacheType.APP_TEMP);
    }

    /**
     * 清理应用日志
     */
    public CleanResult cleanAppLogs() {
        return cleanCache(CacheType.APP_LOGS);
    }

    /**
     * 清理超过指定天数的缓存文件
     */
    public long cleanOlderThan(int days) {
        // 简化实现，实际需要遍历文件判断修改时间
        return 0;
    }

    /**
     * 计算所有缓存的总大小
     */
    public long getTotalCacheSize() {
        long total = 0;
        for (CacheType type : CacheType.values()) {
            CacheInfo info = scanCache(type);
            if (info != null) {
                total += info.getSize();
            }
        }
        return total;
    }

    /**
     * 获取所有安全缓存的总大小
     */
    public long getSafeCacheSize() {
        long total = 0;
        for (CacheType type : CacheType.values()) {
            if (type.isSafeToClean()) {
                CacheInfo info = scanCache(type);
                if (info != null) {
                    total += info.getSize();
                }
            }
        }
        return total;
    }

    // 通知方法

    private void notifyCleanStart(CacheType type) {
        synchronized (listeners) {
            for (CleanListener listener : listeners) {
                try {
                    listener.onCleanStart(type);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    private void notifyCleanComplete(CleanResult result) {
        synchronized (listeners) {
            for (CleanListener listener : listeners) {
                try {
                    listener.onCleanComplete(result);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    // 添加/移除监听器

    public void addCleanListener(CleanListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    public void removeCleanListener(CleanListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    /**
     * 清理监听器接口
     */
    public interface CleanListener {
        void onCleanStart(CacheType type);
        void onCleanComplete(CleanResult result);
    }
}
