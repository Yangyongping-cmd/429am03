package com.litelink.persistence.dao;

import java.util.List;

/**
 * 通用DAO接口
 * 定义基本的CRUD操作
 * @param <T> 实体类型
 * @param <K> 主键类型
 */
public interface BaseDAO<T, K> {

    /**
     * 插入实体
     * @param entity 实体对象
     * @return 影响的行数
     */
    int insert(T entity);

    /**
     * 根据ID更新实体
     * @param entity 实体对象
     * @return 影响的行数
     */
    int update(T entity);

    /**
     * 根据ID删除实体
     * @param id 主键ID
     * @return 影响的行数
     */
    int delete(K id);

    /**
     * 根据ID查询实体
     * @param id 主键ID
     * @return 实体对象，不存在则返回null
     */
    T findById(K id);

    /**
     * 查询所有实体
     * @return 实体列表
     */
    List<T> findAll();

    /**
     * 查询实体总数
     * @return 总数
     */
    long count();

    /**
     * 判断实体是否存在
     * @param id 主键ID
     * @return 存在返回true，否则返回false
     */
    boolean exists(K id);
}
