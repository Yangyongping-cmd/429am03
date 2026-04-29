package com.litelink.persistence.dao;

import com.litelink.persistence.entity.Favorite;

import java.util.List;

/**
 * 收藏数据访问接口
 */
public interface FavoriteDAO extends BaseDAO<Favorite, Long> {

    /**
     * 分页查询收藏（按创建时间倒序）
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 收藏列表
     */
    List<Favorite> findByPage(int page, int size);

    /**
     * 根据分类查询收藏
     * @param category 分类名称
     * @return 收藏列表
     */
    List<Favorite> findByCategory(String category);

    /**
     * 获取所有分类名称
     * @return 分类名称列表
     */
    List<String> findAllCategories();

    /**
     * 搜索收藏（标题或内容模糊匹配）
     * @param keyword 搜索关键词
     * @return 收藏列表
     */
    List<Favorite> search(String keyword);

    /**
     * 根据标签搜索收藏
     * @param tag 标签
     * @return 收藏列表
     */
    List<Favorite> findByTag(String tag);

    /**
     * 获取所有标签
     * @return 标签列表
     */
    List<String> findAllTags();

    /**
     * 增加使用次数
     * @param id 记录ID
     * @return 影响的行数
     */
    int incrementUseCount(Long id);

    /**
     * 更新分类
     * @param id 记录ID
     * @param category 新分类
     * @return 影响的行数
     */
    int updateCategory(Long id, String category);

    /**
     * 批量更新分类
     * @param oldCategory 旧分类
     * @param newCategory 新分类
     * @return 影响的行数
     */
    int updateCategoryBatch(String oldCategory, String newCategory);

    /**
     * 删除指定分类的所有收藏
     * @param category 分类名称
     * @return 删除的数量
     */
    int deleteByCategory(String category);

    /**
     * 清空所有收藏
     * @return 删除的数量
     */
    int clearAll();

    /**
     * 检查标题是否已存在
     * @param title 标题
     * @param excludeId 排除的ID（可选）
     * @return 存在返回true，否则返回false
     */
    boolean existsByTitle(String title, Long excludeId);

    /**
     * 获取最近使用的收藏（按最后使用时间倒序）
     * @param limit 数量限制
     * @return 收藏列表
     */
    List<Favorite> findRecentlyUsed(int limit);

    /**
     * 获取最常使用的收藏（按使用次数倒序）
     * @param limit 数量限制
     * @return 收藏列表
     */
    List<Favorite> findMostUsed(int limit);

    /**
     * 根据内容类型查询
     * @param contentType 内容类型
     * @return 收藏列表
     */
    List<Favorite> findByContentType(String contentType);

    /**
     * 删除超过最大数量的旧记录
     * @param maxCount 最大保留数量
     * @return 删除的数量
     */
    int deleteOldRecords(int maxCount);
}
