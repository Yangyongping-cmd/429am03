package com.litelink.core.util;

import com.litelink.core.constant.AppConstants;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件工具类
 * 封装常用文件操作，基于Apache Commons IO增强
 */
public class FileUtil {

    private static final Logger logger = LogManager.getLogger(FileUtil.class);

    // 图片文件扩展名
    private static final String[] IMAGE_EXTENSIONS = {"jpg", "jpeg", "png", "gif", "bmp", "webp"};
    // 文档文件扩展名
    private static final String[] DOCUMENT_EXTENSIONS = {"doc", "docx", "pdf", "txt", "xls", "xlsx", "ppt", "pptx"};
    // 压缩文件扩展名
    private static final String[] ARCHIVE_EXTENSIONS = {"zip", "rar", "7z", "tar", "gz", "bz2"};
    // 视频文件扩展名
    private static final String[] VIDEO_EXTENSIONS = {"mp4", "avi", "mkv", "mov", "wmv", "flv"};
    // 音频文件扩展名
    private static final String[] AUDIO_EXTENSIONS = {"mp3", "wav", "flac", "aac", "ogg", "wma"};

    /**
     * 获取文件扩展名
     */
    public static String getExtension(String filename) {
        return FilenameUtils.getExtension(filename).toLowerCase();
    }

    /**
     * 获取文件名（不含扩展名）
     */
    public static String getBaseName(String filename) {
        return FilenameUtils.getBaseName(filename);
    }

    /**
     * 获取文件名
     */
    public static String getName(String path) {
        return FilenameUtils.getName(path);
    }

    /**
     * 获取目录路径
     */
    public static String getPath(String fullPath) {
        return FilenameUtils.getPath(fullPath);
    }

    /**
     * 判断文件是否存在
     */
    public static boolean exists(String path) {
        return new File(path).exists();
    }

    /**
     * 判断是否为文件
     */
    public static boolean isFile(String path) {
        return new File(path).isFile();
    }

    /**
     * 判断是否为目录
     */
    public static boolean isDirectory(String path) {
        return new File(path).isDirectory();
    }

    /**
     * 创建目录
     */
    public static boolean mkdirs(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            boolean result = dir.mkdirs();
            if (result) {
                logger.info("目录已创建: {}", path);
            }
            return result;
        }
        return true;
    }

    /**
     * 创建文件
     */
    public static boolean createFile(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                // 确保父目录存在
                String parent = file.getParent();
                if (parent != null) {
                    mkdirs(parent);
                }
                boolean result = file.createNewFile();
                if (result) {
                    logger.info("文件已创建: {}", path);
                }
                return result;
            }
            return true;
        } catch (IOException e) {
            logger.error("创建文件失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 删除文件或目录
     */
    public static boolean delete(String path) {
        try {
            File file = new File(path);
            if (file.isDirectory()) {
                FileUtils.deleteDirectory(file);
            } else {
                FileUtils.deleteQuietly(file);
            }
            logger.info("已删除: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("删除失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 复制文件
     */
    public static boolean copyFile(String source, String destination) {
        try {
            Path sourcePath = new File(source).toPath();
            Path destPath = new File(destination).toPath();

            // 确保目标目录存在
            String destDir = destPath.getParent().toString();
            mkdirs(destDir);

            Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("文件已复制: {} -> {}", source, destination);
            return true;
        } catch (IOException e) {
            logger.error("复制文件失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 移动文件
     */
    public static boolean moveFile(String source, String destination) {
        try {
            Path sourcePath = new File(source).toPath();
            Path destPath = new File(destination).toPath();

            // 确保目标目录存在
            String destDir = destPath.getParent().toString();
            mkdirs(destDir);

            Files.move(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("文件已移动: {} -> {}", source, destination);
            return true;
        } catch (IOException e) {
            logger.error("移动文件失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取文件大小
     */
    public static long getFileSize(String path) {
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            return file.length();
        }
        return 0;
    }

    /**
     * 获取目录大小
     */
    public static long getDirectorySize(String path) {
        try {
            return FileUtils.sizeOfDirectory(new File(path));
        } catch (Exception e) {
            logger.error("获取目录大小失败: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * 读取文件内容为字符串
     */
    public static String readFileToString(String path, String charset) {
        try {
            return FileUtils.readFileToString(new File(path), charset);
        } catch (IOException e) {
            logger.error("读取文件失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 读取文件内容为字符串（UTF-8）
     */
    public static String readFileToString(String path) {
        return readFileToString(path, "UTF-8");
    }

    /**
     * 将字符串写入文件
     */
    public static boolean writeStringToFile(String path, String content, String charset, boolean append) {
        try {
            File file = new File(path);
            // 确保父目录存在
            String parent = file.getParent();
            if (parent != null) {
                mkdirs(parent);
            }
            FileUtils.writeStringToFile(file, content, charset, append);
            logger.info("已写入文件: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("写入文件失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 将字符串写入文件（UTF-8，覆盖）
     */
    public static boolean writeStringToFile(String path, String content) {
        return writeStringToFile(path, content, "UTF-8", false);
    }

    /**
     * 判断是否为图片文件
     */
    public static boolean isImageFile(String filename) {
        String ext = getExtension(filename);
        for (String imageExt : IMAGE_EXTENSIONS) {
            if (imageExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为文档文件
     */
    public static boolean isDocumentFile(String filename) {
        String ext = getExtension(filename);
        for (String docExt : DOCUMENT_EXTENSIONS) {
            if (docExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为压缩文件
     */
    public static boolean isArchiveFile(String filename) {
        String ext = getExtension(filename);
        for (String arcExt : ARCHIVE_EXTENSIONS) {
            if (arcExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为视频文件
     */
    public static boolean isVideoFile(String filename) {
        String ext = getExtension(filename);
        for (String videoExt : VIDEO_EXTENSIONS) {
            if (videoExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否为音频文件
     */
    public static boolean isAudioFile(String filename) {
        String ext = getExtension(filename);
        for (String audioExt : AUDIO_EXTENSIONS) {
            if (audioExt.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件类型
     */
    public static FileType getFileType(String filename) {
        if (isImageFile(filename)) {
            return FileType.IMAGE;
        } else if (isDocumentFile(filename)) {
            return FileType.DOCUMENT;
        } else if (isArchiveFile(filename)) {
            return FileType.ARCHIVE;
        } else if (isVideoFile(filename)) {
            return FileType.VIDEO;
        } else if (isAudioFile(filename)) {
            return FileType.AUDIO;
        } else {
            return FileType.OTHER;
        }
    }

    /**
     * 列出目录下的所有文件
     */
    public static List<File> listFiles(String directory, boolean recursive) {
        List<File> files = new ArrayList<>();
        File dir = new File(directory);
        if (dir.exists() && dir.isDirectory()) {
            if (recursive) {
                collectFiles(dir, files);
            } else {
                File[] fileArray = dir.listFiles();
                if (fileArray != null) {
                    for (File file : fileArray) {
                        if (file.isFile()) {
                            files.add(file);
                        }
                    }
                }
            }
        }
        return files;
    }

    /**
     * 递归收集文件
     */
    private static void collectFiles(File dir, List<File> files) {
        File[] fileArray = dir.listFiles();
        if (fileArray != null) {
            for (File file : fileArray) {
                if (file.isFile()) {
                    files.add(file);
                } else if (file.isDirectory()) {
                    collectFiles(file, files);
                }
            }
        }
    }

    /**
     * 获取临时目录
     */
    public static String getTempDirectory() {
        return System.getProperty("java.io.tmpdir");
    }

    /**
     * 获取应用数据目录下的传输目录
     */
    public static String getTransferDirectory() {
        String appDataDir = System.getProperty("user.home") + AppConstants.FILE_SEPARATOR + AppConstants.APP_DATA_DIR;
        String transferDir = appDataDir + AppConstants.FILE_SEPARATOR + AppConstants.TRANSFER_DIR;
        mkdirs(transferDir);
        return transferDir;
    }

    /**
     * 文件类型枚举
     */
    public enum FileType {
        IMAGE("图片"),
        DOCUMENT("文档"),
        ARCHIVE("压缩包"),
        VIDEO("视频"),
        AUDIO("音频"),
        OTHER("其他");

        private final String description;

        FileType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
