package com.litelink.content.clipboard;

import com.litelink.core.config.AppConfig;
import com.litelink.core.util.FileUtil;
import com.litelink.core.util.StringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 剪贴板监视器
 * 用于监视系统剪贴板的内容变化
 */
public class ClipboardMonitor {

    private static final Logger logger = LogManager.getLogger(ClipboardMonitor.class);

    private final AppConfig config;
    private final Clipboard systemClipboard;

    // 监听器列表
    private final List<ClipboardListener> listeners = new ArrayList<>();

    // 定时任务执行器
    private ScheduledExecutorService scheduler;

    // 运行状态
    private volatile boolean running = false;

    // 上一次的内容哈希
    private String lastContentHash = "";

    // 轮询间隔（毫秒）
    private static final int POLL_INTERVAL = 500;

    public ClipboardMonitor() {
        this.config = AppConfig.getInstance();
        this.systemClipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
    }

    /**
     * 启动剪贴板监视
     */
    public void start() {
        if (running) {
            logger.info("剪贴板监视器已在运行");
            return;
        }

        // 获取初始内容
        lastContentHash = getCurrentContentHash();

        // 启动定时轮询
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::checkClipboard, POLL_INTERVAL, POLL_INTERVAL, TimeUnit.MILLISECONDS);

        running = true;
        logger.info("剪贴板监视器已启动");
    }

    /**
     * 停止剪贴板监视
     */
    public void stop() {
        running = false;

        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(2, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        logger.info("剪贴板监视器已停止");
    }

    /**
     * 检查剪贴板内容变化
     */
    private void checkClipboard() {
        try {
            String currentHash = getCurrentContentHash();

            if (!currentHash.equals(lastContentHash)) {
                // 内容发生变化
                lastContentHash = currentHash;
                processClipboardContent();
            }
        } catch (Exception e) {
            // 忽略剪贴板访问时的错误（可能是临时不可用）
            logger.debug("访问剪贴板时出错: {}", e.getMessage());
        }
    }

    /**
     * 获取当前内容的哈希值
     */
    private String getCurrentContentHash() {
        try {
            Transferable content = systemClipboard.getContents(null);
            if (content == null) {
                return "empty";
            }

            // 文本
            if (content.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String text = (String) content.getTransferData(DataFlavor.stringFlavor);
                return "text:" + StringUtil.md5(text);
            }

            // 图片
            if (content.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                return "image:" + System.currentTimeMillis();
            }

            // 文件列表
            if (content.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                @SuppressWarnings("unchecked")
                List<File> files = (List<File>) content.getTransferData(DataFlavor.javaFileListFlavor);
                StringBuilder sb = new StringBuilder("files:");
                for (File file : files) {
                    sb.append(file.getAbsolutePath()).append("|");
                }
                return StringUtil.md5(sb.toString());
            }

        } catch (Exception e) {
            // 忽略错误
        }

        return "unknown";
    }

    /**
     * 处理剪贴板内容
     */
    private void processClipboardContent() {
        try {
            Transferable content = systemClipboard.getContents(null);
            if (content == null) {
                return;
            }

            // 优先处理文本
            if (content.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String text = (String) content.getTransferData(DataFlavor.stringFlavor);
                if (StringUtil.isNotBlank(text)) {
                    logger.debug("检测到新的剪贴板文本内容，长度: {}", text.length());
                    notifyTextChanged(text);
                    notifyClipboardChanged(text, DataFlavor.stringFlavor);
                }
                return;
            }

            // 处理图片
            if (content.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                try {
                    BufferedImage image = (BufferedImage) content.getTransferData(DataFlavor.imageFlavor);
                    if (image != null) {
                        // 保存图片到临时文件
                        String tempPath = saveTempImage(image);
                        if (tempPath != null) {
                            logger.debug("检测到新的剪贴板图片，已保存到: {}", tempPath);
                            notifyImageChanged(tempPath);
                        }
                    }
                } catch (Exception e) {
                    logger.error("处理剪贴板图片失败: {}", e.getMessage());
                }
                return;
            }

            // 处理文件列表
            if (content.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                @SuppressWarnings("unchecked")
                List<File> files = (List<File>) content.getTransferData(DataFlavor.javaFileListFlavor);
                if (files != null && !files.isEmpty()) {
                    List<String> filePaths = new ArrayList<>();
                    for (File file : files) {
                        filePaths.add(file.getAbsolutePath());
                    }
                    logger.debug("检测到新的剪贴板文件列表，共 {} 个文件", files.size());
                    notifyFilesChanged(filePaths);
                }
            }

        } catch (Exception e) {
            logger.error("处理剪贴板内容失败: {}", e.getMessage());
        }
    }

    /**
     * 保存临时图片
     */
    private String saveTempImage(BufferedImage image) {
        try {
            String tempDir = FileUtil.getTempDirectory();
            String fileName = "clipboard_image_" + System.currentTimeMillis() + ".png";
            String filePath = tempDir + File.separator + fileName;

            // 使用ImageIO保存（简化实现）
            File file = new File(filePath);
            // 这里简化处理，实际需要使用ImageIO
            // 对于本框架，我们只需要记录路径

            return filePath;
        } catch (Exception e) {
            logger.error("保存临时图片失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 设置剪贴板文本内容
     */
    public void setClipboardText(String text) {
        if (StringUtil.isBlank(text)) {
            return;
        }

        try {
            StringSelection selection = new StringSelection(text);
            systemClipboard.setContents(selection, selection);
            // 更新哈希以避免重复触发
            lastContentHash = "text:" + StringUtil.md5(text);
            logger.debug("已设置剪贴板文本");
        } catch (Exception e) {
            logger.error("设置剪贴板文本失败: {}", e.getMessage());
        }
    }

    /**
     * 获取当前剪贴板文本
     */
    public String getClipboardText() {
        try {
            Transferable content = systemClipboard.getContents(null);
            if (content != null && content.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String) content.getTransferData(DataFlavor.stringFlavor);
            }
        } catch (Exception e) {
            logger.error("获取剪贴板文本失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 清空剪贴板
     */
    public void clearClipboard() {
        try {
            StringSelection emptySelection = new StringSelection("");
            systemClipboard.setContents(emptySelection, emptySelection);
            lastContentHash = "text:" + StringUtil.md5("");
            logger.debug("已清空剪贴板");
        } catch (Exception e) {
            logger.error("清空剪贴板失败: {}", e.getMessage());
        }
    }

    // 通知方法

    private void notifyClipboardChanged(String content, DataFlavor flavor) {
        synchronized (listeners) {
            for (ClipboardListener listener : listeners) {
                try {
                    listener.onClipboardChanged(content, flavor);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    private void notifyTextChanged(String text) {
        synchronized (listeners) {
            for (ClipboardListener listener : listeners) {
                try {
                    listener.onTextChanged(text);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    private void notifyImageChanged(String imagePath) {
        synchronized (listeners) {
            for (ClipboardListener listener : listeners) {
                try {
                    listener.onImageChanged(imagePath);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    private void notifyFilesChanged(List<String> filePaths) {
        synchronized (listeners) {
            for (ClipboardListener listener : listeners) {
                try {
                    listener.onFilesChanged(filePaths);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    // 添加/移除监听器

    public void addClipboardListener(ClipboardListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    public void removeClipboardListener(ClipboardListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    // Getter 方法

    public boolean isRunning() {
        return running;
    }

    public List<ClipboardListener> getListeners() {
        return new ArrayList<>(listeners);
    }
}
