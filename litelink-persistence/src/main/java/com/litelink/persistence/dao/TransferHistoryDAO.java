package com.litelink.persistence.dao;

import com.litelink.persistence.entity.TransferHistory;

import java.util.List;

/**
 * 传输记录数据访问接口
 */
public interface TransferHistoryDAO extends BaseDAO<TransferHistory, Long> {

    /**
     * 根据传输ID查询
     * @param transferId 传输ID
     * @return 传输记录，不存在则返回null
     */
    TransferHistory findByTransferId(String transferId);

    /**
     * 分页查询传输记录（按创建时间倒序）
     * @param page 页码（从0开始）
     * @param size 每页数量
     * @return 传输记录列表
     */
    List<TransferHistory> findByPage(int page, int size);

    /**
     * 按传输方向查询
     * @param direction 传输方向（SEND/RECEIVE）
     * @return 传输记录列表
     */
    List<TransferHistory> findByDirection(String direction);

    /**
     * 按传输状态查询
     * @param status 传输状态
     * @return 传输记录列表
     */
    List<TransferHistory> findByStatus(String status);

    /**
     * 按传输类型查询
     * @param type 传输类型
     * @return 传输记录列表
     */
    List<TransferHistory> findByType(String type);

    /**
     * 搜索传输记录（文件名、设备名称、IP地址模糊匹配）
     * @param keyword 搜索关键词
     * @return 传输记录列表
     */
    List<TransferHistory> search(String keyword);

    /**
     * 更新传输进度
     * @param transferId 传输ID
     * @param progress 进度值（0-100）
     * @return 影响的行数
     */
    int updateProgress(String transferId, int progress);

    /**
     * 更新传输状态
     * @param transferId 传输ID
     * @param status 新状态
     * @return 影响的行数
     */
    int updateStatus(String transferId, String status);

    /**
     * 标记传输完成
     * @param transferId 传输ID
     * @return 影响的行数
     */
    int markAsCompleted(String transferId);

    /**
     * 标记传输失败
     * @param transferId 传输ID
     * @return 影响的行数
     */
    int markAsFailed(String transferId);

    /**
     * 标记传输已取消
     * @param transferId 传输ID
     * @return 影响的行数
     */
    int markAsCancelled(String transferId);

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
     * 清空所有传输记录
     * @return 删除的数量
     */
    int clearAll();

    /**
     * 获取指定时间范围内的传输记录
     * @param startTime 开始时间戳
     * @param endTime 结束时间戳
     * @return 传输记录列表
     */
    List<TransferHistory> findByTimeRange(long startTime, long endTime);

    /**
     * 获取最近的传输记录
     * @param limit 数量限制
     * @return 传输记录列表
     */
    List<TransferHistory> findRecent(int limit);

    /**
     * 统计指定状态的传输数量
     * @param status 状态
     * @return 数量
     */
    long countByStatus(String status);

    /**
     * 统计指定方向的传输数量
     * @param direction 方向
     * @return 数量
     */
    long countByDirection(String direction);
}
