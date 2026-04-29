package com.litelink.resource.organizer;

import com.litelink.core.constant.AppConstants;
import com.litelink.core.util.FileUtil;
import com.litelink.core.util.StringUtil;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件分类整理器
 * 负责将零散文件按类型、日期等规则分类整理
 */
public class FileOrganizer {

    private static final Logger logger = LogManager.getLogger(FileOrganizer.class);

    // 整理监听器列表
    private final List<OrganizeListener> listeners = new ArrayList<>();

    /**
     * 文件分类规则
     */
    public enum CategoryRule {
        /**
         * 按文件类型分类
         */
        BY_TYPE("按文件类型"),
        /**
         * 按创建日期分类
         */
        BY_CREATE_DATE("按创建日期"),
        /**
         * 按修改日期分类
         */
        BY_MODIFY_DATE("按修改日期"),
        /**
         * 按文件大小分类
         */
        BY_SIZE("按文件大小"),
        /**
         * 按首字母分类
         */
        BY_FIRST_LETTER("按首字母");

        private final String displayName;

        CategoryRule(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 文件分类信息
     */
    public static class FileCategory {
        private String categoryName;
        private String targetPath;
        private List<File> files = new ArrayList<>();

        public FileCategory(String categoryName, String targetPath) {
            this.categoryName = categoryName;
            this.targetPath = targetPath;
        }

        public void addFile(File file) {
            files.add(file);
        }

        public String getCategoryName() {
            return categoryName;
        }

        public String getTargetPath() {
            return targetPath;
        }

        public List<File> getFiles() {
            return files;
        }

        public int getFileCount() {
            return files.size();
        }

        public long getTotalSize() {
            long total = 0;
            for (File file : files) {
                if (file.exists()) {
                    total += file.length();
                }
            }
            return total;
        }

        public String getFormattedTotalSize() {
            return StringUtil.formatFileSize(getTotalSize());
        }
    }

    /**
     * 整理结果
     */
    public static class OrganizeResult {
        private boolean success;
        private int totalFiles;
        private int organizedFiles;
        private int failedFiles;
        private long totalSize;
        private List<String> failedFilesList = new ArrayList<>();
        private String message;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public int getTotalFiles() {
            return totalFiles;
        }

        public void setTotalFiles(int totalFiles) {
            this.totalFiles = totalFiles;
        }

        public int getOrganizedFiles() {
            return organizedFiles;
        }

        public void setOrganizedFiles(int organizedFiles) {
            this.organizedFiles = organizedFiles;
        }

        public int getFailedFiles() {
            return failedFiles;
        }

        public void setFailedFiles(int failedFiles) {
            this.failedFiles = failedFiles;
        }

        public long getTotalSize() {
            return totalSize;
        }

        public void setTotalSize(long totalSize) {
            this.totalSize = totalSize;
        }

        public List<String> getFailedFilesList() {
            return failedFilesList;
        }

        public void addFailedFile(String path) {
            failedFilesList.add(path);
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getFormattedTotalSize() {
            return StringUtil.formatFileSize(totalSize);
        }
    }

    /**
     * 预览文件分类（不实际移动）
     */
    public List<FileCategory> previewOrganize(String sourceDir, CategoryRule rule) {
        return previewOrganize(sourceDir, sourceDir, rule);
    }

    /**
     * 预览文件分类（不实际移动）
     */
    public List<FileCategory> previewOrganize(String sourceDir, String targetDir, CategoryRule rule) {
        if (StringUtil.isBlank(sourceDir)) {
            return new ArrayList<>();
        }

        File source = new File(sourceDir);
        if (!source.exists() || !source.isDirectory()) {
            return new ArrayList<>();
        }

        List<File> files = FileUtil.listFiles(sourceDir, false);
        Map<String, FileCategory> categoryMap = new HashMap<>();

        for (File file : files) {
            if (file.isFile()) {
                String categoryName = getCategoryName(file, rule);
                String categoryPath = targetDir + File.separator + categoryName;

                FileCategory category = categoryMap.computeIfAbsent(categoryName,
                        k -> new FileCategory(categoryName, categoryPath));
                category.addFile(file);
            }
        }

        return new ArrayList<>(categoryMap.values());
    }

    /**
     * 执行文件分类整理
     */
    public OrganizeResult organizeFiles(String sourceDir, CategoryRule rule) {
        return organizeFiles(sourceDir, sourceDir, rule, false);
    }

    /**
     * 执行文件分类整理
     */
    public OrganizeResult organizeFiles(String sourceDir, String targetDir, CategoryRule rule, boolean copyMode) {
        OrganizeResult result = new OrganizeResult();
        result.setSuccess(false);

        if (StringUtil.isBlank(sourceDir)) {
            result.setMessage("源目录为空");
            return result;
        }

        File source = new File(sourceDir);
        if (!source.exists() || !source.isDirectory()) {
            result.setMessage("源目录不存在或不是目录");
            return result;
        }

        // 通知开始整理
        notifyOrganizeStart(sourceDir, targetDir, rule);

        List<FileCategory> categories = previewOrganize(sourceDir, targetDir, rule);
        int totalFiles = 0;
        for (FileCategory category : categories) {
            totalFiles += category.getFileCount();
        }
        result.setTotalFiles(totalFiles);

        int organizedCount = 0;
        int failedCount = 0;
        long totalSize = 0;

        for (FileCategory category : categories) {
            // 确保目标目录存在
            FileUtil.mkdirs(category.getTargetPath());

            for (File file : category.getFiles()) {
                totalSize += file.length();

                try {
                    String destPath = category.getTargetPath() + File.separator + file.getName();
                    destPath = getUniquePath(destPath);

                    if (copyMode) {
                        Files.copy(file.toPath(), Paths.get(destPath), StandardCopyOption.REPLACE_EXISTING);
                        logger.debug("已复制文件: {} -> {}", file.getAbsolutePath(), destPath);
                    } else {
                        Files.move(file.toPath(), Paths.get(destPath), StandardCopyOption.REPLACE_EXISTING);
                        logger.debug("已移动文件: {} -> {}", file.getAbsolutePath(), destPath);
                    }

                    organizedCount++;
                } catch (IOException e) {
                    logger.error("处理文件失败: {} - {}", file.getAbsolutePath(), e.getMessage());
                    failedCount++;
                    result.addFailedFile(file.getAbsolutePath());
                }
            }
        }

        result.setOrganizedFiles(organizedCount);
        result.setFailedFiles(failedCount);
        result.setTotalSize(totalSize);
        result.setSuccess(true);
        result.setMessage(String.format("整理完成：成功 %d 个，失败 %d 个", organizedCount, failedCount));

        // 通知整理完成
        notifyOrganizeComplete(result);

        return result;
    }

    /**
     * 获取分类名称
     */
    private String getCategoryName(File file, CategoryRule rule) {
        switch (rule) {
            case BY_TYPE:
                return getTypeCategory(file);
            case BY_CREATE_DATE:
                return getDateCategory(file, true);
            case BY_MODIFY_DATE:
                return getDateCategory(file, false);
            case BY_SIZE:
                return getSizeCategory(file);
            case BY_FIRST_LETTER:
                return getFirstLetterCategory(file);
            default:
                return "其他";
        }
    }

    /**
     * 按类型获取分类
     */
    private String getTypeCategory(File file) {
        String ext = FileUtil.getExtension(file.getName()).toLowerCase();

        // 图片
        if (FileUtil.isImageFile(file.getName())) {
            return "图片";
        }
        // 文档
        if (FileUtil.isDocumentFile(file.getName())) {
            return "文档";
        }
        // 视频
        if (FileUtil.isVideoFile(file.getName())) {
            return "视频";
        }
        // 音频
        if (FileUtil.isAudioFile(file.getName())) {
            return "音频";
        }
        // 压缩包
        if (FileUtil.isArchiveFile(file.getName())) {
            return "压缩包";
        }
        // 程序文件
        if (ext.equals("exe") || ext.equals("msi") || ext.equals("apk") || 
            ext.equals("dmg") || ext.equals("deb") || ext.equals("rpm")) {
            return "程序";
        }
        // 代码文件
        if (ext.equals("java") || ext.equals("py") || ext.equals("js") || ext.equals("html") ||
            ext.equals("css") || ext.equals("xml") || ext.equals("json") || ext.equals("sql") ||
            ext.equals("c") || ext.equals("cpp") || ext.equals("cs") || ext.equals("go") ||
            ext.equals("rs") || ext.equals("kt") || ext.equals("swift")) {
            return "代码";
        }

        return "其他";
    }

    /**
     * 按日期获取分类
     */
    private String getDateCategory(File file, boolean byCreateTime) {
        try {
            Path path = file.toPath();
            long time;

            if (byCreateTime) {
                time = (long) Files.getAttribute(path, "creationTime");
            } else {
                time = file.lastModified();
            }

            java.time.LocalDate date = new java.sql.Date(time).toLocalDate();
            return String.format("%d-%02d", date.getYear(), date.getMonthValue());
        } catch (Exception e) {
            logger.warn("获取文件时间失败: {}", e.getMessage());
            return "其他";
        }
    }

    /**
     * 按大小获取分类
     */
    private String getSizeCategory(File file) {
        long size = file.length();
        if (size < 1024 * 100) { // < 100KB
            return "小文件(<100KB)";
        } else if (size < 1024 * 1024) { // < 1MB
            return "中型文件(100KB-1MB)";
        } else if (size < 1024 * 1024 * 10) { // < 10MB
            return "大文件(1MB-10MB)";
        } else if (size < 1024 * 1024 * 100) { // < 100MB
            return "超大文件(10MB-100MB)";
        } else {
            return "巨大文件(>100MB)";
        }
    }

    /**
     * 按首字母获取分类
     */
    private String getFirstLetterCategory(File file) {
        String name = file.getName();
        if (StringUtil.isBlank(name)) {
            return "其他";
        }

        char first = Character.toUpperCase(name.charAt(0));

        // 数字
        if (Character.isDigit(first)) {
            return "0-9";
        }

        // 英文字母
        if (first >= 'A' && first <= 'Z') {
            return String.valueOf(first);
        }

        // 中文字符（按拼音首字母，简化处理，统一放中文）
        if (Character.toString(first).matches("[\\u4e00-\\u9fa5]")) {
            return "中文";
        }

        return "其他";
    }

    /**
     * 获取唯一路径（防止重名）
     */
    private String getUniquePath(String path) {
        if (!new File(path).exists()) {
            return path;
        }

        String dir = FileUtil.getPath(path);
        String baseName = FileUtil.getBaseName(path);
        String ext = FileUtil.getExtension(path);

        int counter = 1;
        String newPath;
        do {
            if (ext.isEmpty()) {
                newPath = dir + File.separator + baseName + "_" + counter;
            } else {
                newPath = dir + File.separator + baseName + "_" + counter + "." + ext;
            }
            counter++;
        } while (new File(newPath).exists());

        return newPath;
    }

    /**
     * 整理下载目录
     */
    public OrganizeResult organizeDownloads(CategoryRule rule) {
        String downloadsDir = AppConstants.USER_HOME + File.separator + "Downloads";
        return organizeFiles(downloadsDir, rule);
    }

    /**
     * 整理桌面
     */
    public OrganizeResult organizeDesktop(CategoryRule rule) {
        String desktopDir;
        if (AppConstants.IS_WINDOWS) {
            desktopDir = AppConstants.USER_HOME + File.separator + "Desktop";
        } else if (AppConstants.IS_MAC) {
            desktopDir = AppConstants.USER_HOME + File.separator + "Desktop";
        } else {
            desktopDir = AppConstants.USER_HOME + File.separator + "Desktop";
        }
        return organizeFiles(desktopDir, rule);
    }

    // 通知方法

    private void notifyOrganizeStart(String sourceDir, String targetDir, CategoryRule rule) {
        synchronized (listeners) {
            for (OrganizeListener listener : listeners) {
                try {
                    listener.onOrganizeStart(sourceDir, targetDir, rule);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    private void notifyOrganizeComplete(OrganizeResult result) {
        synchronized (listeners) {
            for (OrganizeListener listener : listeners) {
                try {
                    listener.onOrganizeComplete(result);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    // 添加/移除监听器

    public void addOrganizeListener(OrganizeListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    public void removeOrganizeListener(OrganizeListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    /**
     * 整理监听器接口
     */
    public interface OrganizeListener {
        void onOrganizeStart(String sourceDir, String targetDir, CategoryRule rule);
        void onOrganizeComplete(OrganizeResult result);
    }
}
