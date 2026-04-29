package com.litelink.persistence.dao.impl;

import com.litelink.persistence.dao.FavoriteDAO;
import com.litelink.persistence.db.DBConnectionManager;
import com.litelink.persistence.entity.Favorite;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 收藏数据访问实现类
 */
public class FavoriteDAOImpl implements FavoriteDAO {

    private static final Logger logger = LogManager.getLogger(FavoriteDAOImpl.class);

    private final DBConnectionManager connectionManager;

    public FavoriteDAOImpl() {
        this.connectionManager = DBConnectionManager.getInstance();
    }

    public FavoriteDAOImpl(DBConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public int insert(Favorite entity) {
        String sql = "INSERT INTO favorites (title, content, content_type, category, tags) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getTitle());
            stmt.setString(2, entity.getContent());
            stmt.setString(3, entity.getContentType() != null ? entity.getContentType() : "TEXT");
            stmt.setString(4, entity.getCategory() != null ? entity.getCategory() : "default");
            stmt.setString(5, entity.getTags());

            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getLong(1));
                    }
                }
            }
            logger.debug("插入收藏记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("插入收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(Favorite entity) {
        String sql = "UPDATE favorites SET title = ?, content = ?, content_type = ?, category = ?, " +
                "tags = ?, update_time = CURRENT_TIMESTAMP, use_count = ? WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entity.getTitle());
            stmt.setString(2, entity.getContent());
            stmt.setString(3, entity.getContentType());
            stmt.setString(4, entity.getCategory());
            stmt.setString(5, entity.getTags());
            stmt.setInt(6, entity.getUseCount() != null ? entity.getUseCount() : 0);
            stmt.setLong(7, entity.getId());

            int result = stmt.executeUpdate();
            logger.debug("更新收藏记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("更新收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM favorites WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("删除收藏记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public Favorite findById(Long id) {
        String sql = "SELECT * FROM favorites WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询收藏失败: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<Favorite> findAll() {
        String sql = "SELECT * FROM favorites ORDER BY create_time DESC";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> findByPage(int page, int size) {
        int offset = page * size;
        String sql = "SELECT * FROM favorites ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, size);
            stmt.setInt(2, offset);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("分页查询收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> findByCategory(String category) {
        String sql = "SELECT * FROM favorites WHERE category = ? ORDER BY create_time DESC";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按分类查询收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<String> findAllCategories() {
        String sql = "SELECT DISTINCT category FROM favorites ORDER BY category";
        List<String> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            logger.error("查询所有分类失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> search(String keyword) {
        String sql = "SELECT * FROM favorites WHERE title LIKE ? OR content LIKE ? ORDER BY create_time DESC";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("搜索收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> findByTag(String tag) {
        String sql = "SELECT * FROM favorites WHERE tags LIKE ? ORDER BY create_time DESC";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            // 使用逗号分隔，确保匹配完整标签
            stmt.setString(1, "%" + tag + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // 二次过滤，确保标签精确匹配
                    Favorite favorite = mapResultSetToEntity(rs);
                    if (favorite.hasTag(tag)) {
                        list.add(favorite);
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("按标签查询收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<String> findAllTags() {
        String sql = "SELECT tags FROM favorites WHERE tags IS NOT NULL AND tags != ''";
        Set<String> tags = new HashSet<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                String tagsStr = rs.getString("tags");
                if (tagsStr != null && !tagsStr.isEmpty()) {
                    String[] tagArray = tagsStr.split(",");
                    for (String tag : tagArray) {
                        if (tag != null && !tag.trim().isEmpty()) {
                            tags.add(tag.trim());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("查询所有标签失败: {}", e.getMessage());
        }
        return new ArrayList<>(tags);
    }

    @Override
    public int incrementUseCount(Long id) {
        String sql = "UPDATE favorites SET use_count = use_count + 1, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("增加使用次数，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("增加使用次数失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int updateCategory(Long id, String category) {
        String sql = "UPDATE favorites SET category = ?, update_time = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category != null ? category : "default");
            stmt.setLong(2, id);
            int result = stmt.executeUpdate();
            logger.debug("更新分类，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("更新分类失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int updateCategoryBatch(String oldCategory, String newCategory) {
        String sql = "UPDATE favorites SET category = ?, update_time = CURRENT_TIMESTAMP WHERE category = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newCategory != null ? newCategory : "default");
            stmt.setString(2, oldCategory);
            int result = stmt.executeUpdate();
            logger.debug("批量更新分类，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("批量更新分类失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int deleteByCategory(String category) {
        String sql = "DELETE FROM favorites WHERE category = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, category);
            int result = stmt.executeUpdate();
            logger.debug("删除指定分类的收藏，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除指定分类的收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int clearAll() {
        String sql = "DELETE FROM favorites";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int result = stmt.executeUpdate();
            logger.debug("清空收藏，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("清空收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public boolean existsByTitle(String title, Long excludeId) {
        if (title == null || title.isEmpty()) {
            return false;
        }
        String sql;
        if (excludeId != null) {
            sql = "SELECT COUNT(*) FROM favorites WHERE title = ? AND id != ?";
        } else {
            sql = "SELECT COUNT(*) FROM favorites WHERE title = ?";
        }
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            if (excludeId != null) {
                stmt.setLong(2, excludeId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查标题是否存在失败: {}", e.getMessage());
        }
        return false;
    }

    @Override
    public List<Favorite> findRecentlyUsed(int limit) {
        String sql = "SELECT * FROM favorites ORDER BY update_time DESC LIMIT ?";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询最近使用的收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> findMostUsed(int limit) {
        String sql = "SELECT * FROM favorites ORDER BY use_count DESC LIMIT ?";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询最常使用的收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Favorite> findByContentType(String contentType) {
        String sql = "SELECT * FROM favorites WHERE content_type = ? ORDER BY create_time DESC";
        List<Favorite> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, contentType);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按内容类型查询收藏失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM favorites";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("统计收藏数量失败: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public boolean exists(Long id) {
        String sql = "SELECT COUNT(*) FROM favorites WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查收藏是否存在失败: {}", e.getMessage());
        }
        return false;
    }

    @Override
    public int deleteOldRecords(int maxCount) {
        if (maxCount <= 0) {
            return 0;
        }

        long totalCount = count();
        if (totalCount <= maxCount) {
            return 0;
        }

        int deleteCount = (int) (totalCount - maxCount);
        String sql = "DELETE FROM favorites WHERE id IN (SELECT id FROM favorites ORDER BY create_time ASC LIMIT ?)";
        
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deleteCount);
            int result = stmt.executeUpdate();
            logger.debug("删除旧收藏记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除旧收藏记录失败: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * 将ResultSet映射为实体对象
     */
    private Favorite mapResultSetToEntity(ResultSet rs) throws SQLException {
        Favorite entity = new Favorite();
        entity.setId(rs.getLong("id"));
        entity.setTitle(rs.getString("title"));
        entity.setContent(rs.getString("content"));
        entity.setContentType(rs.getString("content_type"));
        entity.setCategory(rs.getString("category"));
        entity.setTags(rs.getString("tags"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setUpdateTime(rs.getTimestamp("update_time"));
        entity.setUseCount(rs.getInt("use_count"));
        return entity;
    }
}
