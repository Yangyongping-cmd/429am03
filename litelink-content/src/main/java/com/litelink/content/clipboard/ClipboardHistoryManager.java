package com.litelink.content.clipboard;

import com.litelink.core.config.AppConfig;
import com.litelink.core.util.StringUtil;
import com.litelink.persistence.dao.ClipboardHistoryDAO;
import com.litelink.persistence.dao.impl.ClipboardHistoryDAOImpl;
import com.litelink.persistence.entity.ClipboardHistory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.datatransfer.DataFlavor;
import java.util.List;

/**
 * 剪贴板历史管理器
 * 负责剪贴板历史的记录、查询和管理
 */
public class ClipboardHistoryManager implements ClipboardListener {

    private static final Logger logger = LogManager.getLogger(ClipboardHistoryManager.class);

    private final AppConfig config;
    private final ClipboardMonitor clipboardMonitor;
    private final ClipboardHistoryDAO clipboardHistoryDAO;

    // 运行状态
    private volatile boolean running = false;

    public ClipboardHistoryManager() {
        this.config = AppConfig.getInstance();
        this.clipboardMonitor = new ClipboardMonitor();
        this.clipboardHistoryDAO = new ClipboardHistoryDAOImpl();
    }

    public ClipboardHistoryManager(ClipboardMonitor clipboardMonitor) {
        this.config = AppConfig.getInstance();
        this.clipboardMonitor = clipboardMonitor;
        this.clipboardHistoryDAO = new ClipboardHistoryDAOImpl();
    }

    /**
     * 启动历史记录服务
     */
    public void start() {
        if (running) {
            logger.info("剪贴板历史管理器已在运行");
            return;
        }

        // 注册为剪贴板监听器
        clipboardMonitor.addClipboardListener(this);

        // 启动监视器（如果还没启动）
        if (!clipboardMonitor.isRunning()) {
            clipboardMonitor.start();
        }

        running = true;
        logger.info("剪贴板历史管理器已启动");
    }

    /**
     * 停止历史记录服务
     */
    public void stop() {
        running = false;

        // 移除监听器
        clipboardMonitor.removeClipboardListener(this);

        logger.info("剪贴板历史管理器已停止");
    }

    // ==================== ClipboardListener 接口实现 ====================

    @Override
    public void onClipboardChanged(String content, DataFlavor flavor) {
        // 由更具体的方法处理
    }

    @Override
    public void onTextChanged(String text) {
        if (!running || StringUtil.isBlank(text)) {
            return;
        }

        // 检查是否与上一条内容相同（避免重复）
        if (isDuplicateContent(text)) {
            logger.debug("跳过重复的剪贴板内容");
            return;
        }

        // 保存到数据库
        saveTextToHistory(text);

        // 检查是否超过最大数量，清理旧记录
        int maxHistory = config.getMaxClipboardHistory();
        clipboardHistoryDAO.deleteOldRecords(maxHistory);
    }

    @Override
    public void onImageChanged(String imagePath) {
        if (!running) {
            return;
        }
        // 图片处理（简化版，保存路径到历史）
        if (imagePath != null) {
            saveToHistory(imagePath, "IMAGE");
        }
    }

    @Override
    public void onFilesChanged(List<String> filePaths) {
        if (!running) {
            return;
        }
        // 文件列表处理
        if (filePaths != null && !filePaths.isEmpty()) {
            String content = String.join("|", filePaths);
            saveToHistory(content, "FILE");
        }
    }

    // ==================== 私有方法 ====================

    /**
     * 检查是否为重复内容
     */
    private boolean isDuplicateContent(String content) {
        // 检查最近的几条记录
        List<ClipboardHistory> recent = clipboardHistoryDAO.findRecentlyUsed(5);
        for (ClipboardHistory history : recent) {
            if (content.equals(history.getContent())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 保存文本到历史
     */
    private void saveTextToHistory(String text) {
        // 限制内容长度
        String content = text;
        if (content.length() > 50000) {
            content = content.substring(0, 50000);
        }

        saveToHistory(content, "TEXT");
    }

    /**
     * 保存到历史
     */
    private void saveToHistory(String content, String contentType) {
        try {
            ClipboardHistory history = new ClipboardHistory();
            history.setContent(content);
            history.setContentType(contentType);
            history.setUseCount(0);
            history.setIsFavorite(false);

            clipboardHistoryDAO.insert(history);
            logger.debug("已保存剪贴板历史，类型: {}, 长度: {}", contentType, content.length());
        } catch (Exception e) {
            logger.error("保存剪贴板历史失败: {}", e.getMessage());
        }
    }

    // ==================== 公共方法 ====================

    /**
     * 获取所有历史记录（分页）
     */
    public List<ClipboardHistory> getHistory(int page, int size) {
        return clipboardHistoryDAO.findByPage(page, size);
    }

    /**
     * 获取所有历史记录
     */
    public List<ClipboardHistory> getAllHistory() {
        return clipboardHistoryDAO.findAll();
    }

    /**
     * 搜索历史记录
     */
    public List<ClipboardHistory> searchHistory(String keyword) {
        if (StringUtil.isBlank(keyword)) {
            return getAllHistory();
        }
        return clipboardHistoryDAO.search(keyword);
    }

    /**
     * 获取收藏的历史记录
     */
    public List<ClipboardHistory> getFavorites() {
        return clipboardHistoryDAO.findFavorites();
    }

    /**
     * 标记为收藏
     */
    public int markAsFavorite(Long id) {
        return clipboardHistoryDAO.markAsFavorite(id);
    }

    /**
     * 取消收藏
     */
    public int unmarkAsFavorite(Long id) {
        return clipboardHistoryDAO.unmarkAsFavorite(id);
    }

    /**
     * 删除历史记录
     */
    public int deleteHistory(Long id) {
        return clipboardHistoryDAO.delete(id);
    }

    /**
     * 清空所有历史记录
     */
    public int clearAllHistory() {
        return clipboardHistoryDAO.clearAll();
    }

    /**
     * 使用历史记录（增加使用次数）
     */
    public void useHistory(Long id) {
        ClipboardHistory history = clipboardHistoryDAO.findById(id);
        if (history != null) {
            // 增加使用次数
            clipboardHistoryDAO.incrementUseCount(id);
            // 复制到剪贴板
            clipboardMonitor.setClipboardText(history.getContent());
            logger.debug("已使用历史记录并复制到剪贴板，ID: {}", id);
        }
    }

    /**
     * 获取历史记录总数
     */
    public long getHistoryCount() {
        return clipboardHistoryDAO.count();
    }

    /**
     * 按类型获取历史记录
     */
    public List<ClipboardHistory> getHistoryByType(String contentType) {
        return clipboardHistoryDAO.findByContentType(contentType);
    }

    /**
     * 复制指定历史记录到剪贴板
     */
    public void copyToClipboard(Long id) {
        ClipboardHistory history = clipboardHistoryDAO.findById(id);
        if (history != null && StringUtil.isNotBlank(history.getContent())) {
            clipboardMonitor.setClipboardText(history.getContent());
            clipboardHistoryDAO.incrementUseCount(id);
            logger.debug("已复制历史记录到剪贴板，ID: {}", id);
        }
    }

    /**
     * 获取最近使用的历史记录
     */
    public List<ClipboardHistory> getRecentlyUsed(int limit) {
        return clipboardHistoryDAO.findRecentlyUsed(limit);
    }

    // Getter 方法

    public boolean isRunning() {
        return running;
    }

    public ClipboardMonitor getClipboardMonitor() {
        return clipboardMonitor;
    }
}
