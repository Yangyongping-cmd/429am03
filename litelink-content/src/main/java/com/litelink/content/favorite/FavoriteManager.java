package com.litelink.content.favorite;

import com.litelink.core.config.AppConfig;
import com.litelink.core.util.StringUtil;
import com.litelink.persistence.dao.FavoriteDAO;
import com.litelink.persistence.dao.impl.FavoriteDAOImpl;
import com.litelink.persistence.entity.Favorite;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * 收藏管理器
 * 负责管理收藏的内容，支持分类、标签、搜索等功能
 */
public class FavoriteManager {

    private static final Logger logger = LogManager.getLogger(FavoriteManager.class);

    private final AppConfig config;
    private final FavoriteDAO favoriteDAO;

    public FavoriteManager() {
        this.config = AppConfig.getInstance();
        this.favoriteDAO = new FavoriteDAOImpl();
    }

    public FavoriteManager(FavoriteDAO favoriteDAO) {
        this.config = AppConfig.getInstance();
        this.favoriteDAO = favoriteDAO;
    }

    /**
     * 添加收藏
     */
    public boolean addFavorite(Favorite favorite) {
        if (favorite == null || StringUtil.isBlank(favorite.getContent())) {
            return false;
        }

        // 设置默认值
        if (StringUtil.isBlank(favorite.getCategory())) {
            favorite.setCategory("default");
        }
        if (StringUtil.isBlank(favorite.getContentType())) {
            favorite.setContentType("TEXT");
        }
        if (favorite.getUseCount() == null) {
            favorite.setUseCount(0);
        }

        int result = favoriteDAO.insert(favorite);
        if (result > 0) {
            logger.info("已添加收藏，标题: {}", favorite.getDisplayTitle());
            // 检查是否超过最大数量，清理旧记录
            int maxFavorites = config.getMaxFavorites();
            favoriteDAO.deleteOldRecords(maxFavorites);
            return true;
        }
        return false;
    }

    /**
     * 添加文本收藏
     */
    public boolean addTextFavorite(String title, String content) {
        Favorite favorite = new Favorite();
        favorite.setTitle(title);
        favorite.setContent(content);
        favorite.setContentType("TEXT");
        return addFavorite(favorite);
    }

    /**
     * 添加带分类的收藏
     */
    public boolean addFavorite(String title, String content, String category) {
        Favorite favorite = new Favorite();
        favorite.setTitle(title);
        favorite.setContent(content);
        favorite.setCategory(category);
        favorite.setContentType("TEXT");
        return addFavorite(favorite);
    }

    /**
     * 更新收藏
     */
    public boolean updateFavorite(Favorite favorite) {
        if (favorite == null || favorite.getId() == null) {
            return false;
        }

        int result = favoriteDAO.update(favorite);
        if (result > 0) {
            logger.info("已更新收藏，ID: {}", favorite.getId());
            return true;
        }
        return false;
    }

    /**
     * 删除收藏
     */
    public boolean deleteFavorite(Long id) {
        if (id == null) {
            return false;
        }

        int result = favoriteDAO.delete(id);
        if (result > 0) {
            logger.info("已删除收藏，ID: {}", id);
            return true;
        }
        return false;
    }

    /**
     * 根据ID获取收藏
     */
    public Favorite getFavorite(Long id) {
        if (id == null) {
            return null;
        }
        return favoriteDAO.findById(id);
    }

    /**
     * 获取所有收藏
     */
    public List<Favorite> getAllFavorites() {
        return favoriteDAO.findAll();
    }

    /**
     * 分页获取收藏
     */
    public List<Favorite> getFavoritesByPage(int page, int size) {
        return favoriteDAO.findByPage(page, size);
    }

    /**
     * 根据分类获取收藏
     */
    public List<Favorite> getFavoritesByCategory(String category) {
        if (StringUtil.isBlank(category)) {
            return getAllFavorites();
        }
        return favoriteDAO.findByCategory(category);
    }

    /**
     * 获取所有分类
     */
    public List<String> getAllCategories() {
        return favoriteDAO.findAllCategories();
    }

    /**
     * 搜索收藏
     */
    public List<Favorite> searchFavorites(String keyword) {
        if (StringUtil.isBlank(keyword)) {
            return getAllFavorites();
        }
        return favoriteDAO.search(keyword);
    }

    /**
     * 根据标签获取收藏
     */
    public List<Favorite> getFavoritesByTag(String tag) {
        if (StringUtil.isBlank(tag)) {
            return getAllFavorites();
        }
        return favoriteDAO.findByTag(tag);
    }

    /**
     * 获取所有标签
     */
    public List<String> getAllTags() {
        return favoriteDAO.findAllTags();
    }

    /**
     * 更新收藏分类
     */
    public boolean updateCategory(Long id, String category) {
        if (id == null) {
            return false;
        }
        int result = favoriteDAO.updateCategory(id, category);
        return result > 0;
    }

    /**
     * 批量更新分类
     */
    public int updateCategoryBatch(String oldCategory, String newCategory) {
        if (StringUtil.isBlank(oldCategory)) {
            return 0;
        }
        return favoriteDAO.updateCategoryBatch(oldCategory, newCategory);
    }

    /**
     * 删除指定分类的所有收藏
     */
    public int deleteByCategory(String category) {
        if (StringUtil.isBlank(category)) {
            return 0;
        }
        return favoriteDAO.deleteByCategory(category);
    }

    /**
     * 清空所有收藏
     */
    public int clearAllFavorites() {
        return favoriteDAO.clearAll();
    }

    /**
     * 使用收藏（增加使用次数）
     */
    public void useFavorite(Long id) {
        if (id == null) {
            return;
        }
        favoriteDAO.incrementUseCount(id);
        logger.debug("已使用收藏，ID: {}", id);
    }

    /**
     * 获取收藏总数
     */
    public long getFavoriteCount() {
        return favoriteDAO.count();
    }

    /**
     * 获取最近使用的收藏
     */
    public List<Favorite> getRecentlyUsed(int limit) {
        return favoriteDAO.findRecentlyUsed(limit);
    }

    /**
     * 获取最常使用的收藏
     */
    public List<Favorite> getMostUsed(int limit) {
        return favoriteDAO.findMostUsed(limit);
    }

    /**
     * 按内容类型获取收藏
     */
    public List<Favorite> getFavoritesByType(String contentType) {
        if (StringUtil.isBlank(contentType)) {
            return getAllFavorites();
        }
        return favoriteDAO.findByContentType(contentType);
    }

    /**
     * 检查标题是否已存在
     */
    public boolean existsByTitle(String title, Long excludeId) {
        if (StringUtil.isBlank(title)) {
            return false;
        }
        return favoriteDAO.existsByTitle(title, excludeId);
    }

    /**
     * 从剪贴板历史添加到收藏
     */
    public boolean addFromClipboardHistory(Long historyId, String title, String category) {
        // 这里需要实现从ClipboardHistory获取内容并添加到收藏
        // 简化实现，实际需要整合
        return false;
    }

    // Getter 方法

    public FavoriteDAO getFavoriteDAO() {
        return favoriteDAO;
    }
}
