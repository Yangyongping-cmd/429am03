package com.litelink.persistence.dao;

import com.litelink.persistence.entity.ClipboardHistory;

import java.util.List;

/**
 * 剪贴板历史数据访问接口
 */
public interface ClipboardHistoryDAO extends BaseDAO<ClipboardHistory, Long> {

    /**
     * 分页查询剪贴板历史（按创建时间倒序）
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 剪贴板历史列表
     */
    List<ClipboardHistory> findByPage(int page, int size);

    /**
     * 查询收藏的剪贴板历史
     * @return 收藏的剪贴板历史列表
     */
    List<ClipboardHistory> findFavorites();

    /**
     * 根据内容类型查询
     * @param contentType 内容类型
     * @return 剪贴板历史列表
     */
    List<ClipboardHistory> findByContentType(String contentType);

    /**
     * 搜索剪贴板历史（内容模糊匹配）
     * @param keyword 搜索关键词
     * @return 剪贴板历史列表
     */
    List<ClipboardHistory> search(String keyword);

    /**
     * 将指定记录标记为收藏
     * @param id 记录ID
     * @return 影响的行数
     */
    int markAsFavorite(Long id);

    /**
     * 取消收藏
     * @param id 记录ID
     * @return 影响的行数
     */
    int unmarkAsFavorite(Long id);

    /**
     * 增加使用次数
     * @param id 记录ID
     * @return 影响的行数
     */
    int incrementUseCount(Long id);

    /**
     * 删除指定时间之前的记录
     * @param timestamp 时间戳
     * @return 删除的数量
     */
    int deleteOlderThan(long timestamp);

    /**
     * 删除超过最大数量的旧记录
     * @param maxCount 最大保留数量
     * @return 删除的数量
     */
    int deleteOldRecords(int maxCount);

    /**
     * 清空所有记录
     * @return 删除的数量
     */
    int clearAll();

    /**
     * 检查内容是否已存在（用于避免重复保存）
     * @param content 内容
     * @param excludeId 排除的ID（可选，用于更新时检查）
     * @return 存在返回true，否则返回false
     */
    boolean existsByContent(String content, Long excludeId);

    /**
     * 获取最近使用的记录（按最后使用时间倒序）
     * @param limit 数量限制
     * @return 剪贴板历史列表
     */
    List<ClipboardHistory> findRecentlyUsed(int limit);
}
