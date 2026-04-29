package com.litelink.persistence.dao.impl;

import com.litelink.persistence.dao.ClipboardHistoryDAO;
import com.litelink.persistence.db.DBConnectionManager;
import com.litelink.persistence.entity.ClipboardHistory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 剪贴板历史数据访问实现类
 */
public class ClipboardHistoryDAOImpl implements ClipboardHistoryDAO {

    private static final Logger logger = LogManager.getLogger(ClipboardHistoryDAOImpl.class);

    private final DBConnectionManager connectionManager;

    public ClipboardHistoryDAOImpl() {
        this.connectionManager = DBConnectionManager.getInstance();
    }

    public ClipboardHistoryDAOImpl(DBConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public int insert(ClipboardHistory entity) {
        String sql = "INSERT INTO clipboard_history (content, content_type, source, is_favorite) VALUES (?, ?, ?, ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getContent());
            stmt.setString(2, entity.getContentType() != null ? entity.getContentType() : "TEXT");
            stmt.setString(3, entity.getSource());
            stmt.setInt(4, entity.getIsFavorite() != null && entity.getIsFavorite() ? 1 : 0);

            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getLong(1));
                    }
                }
            }
            logger.debug("插入剪贴板历史记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("插入剪贴板历史失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(ClipboardHistory entity) {
        String sql = "UPDATE clipboard_history SET content = ?, content_type = ?, source = ?, " +
                "last_use_time = CURRENT_TIMESTAMP, use_count = ?, is_favorite = ? WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entity.getContent());
            stmt.setString(2, entity.getContentType());
            stmt.setString(3, entity.getSource());
            stmt.setInt(4, entity.getUseCount() != null ? entity.getUseCount() : 0);
            stmt.setInt(5, entity.getIsFavorite() != null && entity.getIsFavorite() ? 1 : 0);
            stmt.setLong(6, entity.getId());

            int result = stmt.executeUpdate();
            logger.debug("更新剪贴板历史记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("更新剪贴板历史失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM clipboard_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("删除剪贴板历史记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除剪贴板历史失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public ClipboardHistory findById(Long id) {
        String sql = "SELECT * FROM clipboard_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询剪贴板历史失败: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<ClipboardHistory> findAll() {
        String sql = "SELECT * FROM clipboard_history ORDER BY create_time DESC";
        List<ClipboardHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<ClipboardHistory> findByPage(int page, int size) {
        int offset = page * size;
        String sql = "SELECT * FROM clipboard_history ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<ClipboardHistory> list = new ArrayList<>();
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
            logger.error("分页查询剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<ClipboardHistory> findFavorites() {
        String sql = "SELECT * FROM clipboard_history WHERE is_favorite = 1 ORDER BY create_time DESC";
        List<ClipboardHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            logger.error("查询收藏的剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<ClipboardHistory> findByContentType(String contentType) {
        String sql = "SELECT * FROM clipboard_history WHERE content_type = ? ORDER BY create_time DESC";
        List<ClipboardHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, contentType);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按内容类型查询剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<ClipboardHistory> search(String keyword) {
        String sql = "SELECT * FROM clipboard_history WHERE content LIKE ? ORDER BY create_time DESC";
        List<ClipboardHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("搜索剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public int markAsFavorite(Long id) {
        String sql = "UPDATE clipboard_history SET is_favorite = 1 WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("标记为收藏，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("标记为收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int unmarkAsFavorite(Long id) {
        String sql = "UPDATE clipboard_history SET is_favorite = 0 WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("取消收藏，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("取消收藏失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int incrementUseCount(Long id) {
        String sql = "UPDATE clipboard_history SET use_count = use_count + 1, last_use_time = CURRENT_TIMESTAMP WHERE id = ?";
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
    public int deleteOlderThan(long timestamp) {
        String sql = "DELETE FROM clipboard_history WHERE is_favorite = 0 AND create_time < datetime(?, 'unixepoch')";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, timestamp / 1000); // SQLite使用秒级时间戳
            int result = stmt.executeUpdate();
            logger.debug("删除旧记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除旧记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int deleteOldRecords(int maxCount) {
        // 先统计总数
        long totalCount = count();
        if (totalCount <= maxCount) {
            return 0;
        }
        // 需要删除的数量
        int deleteCount = (int) (totalCount - maxCount);
        // 删除旧的非收藏记录
        String sql = "DELETE FROM clipboard_history WHERE id IN (" +
                "SELECT id FROM clipboard_history WHERE is_favorite = 0 ORDER BY create_time ASC LIMIT ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deleteCount);
            int result = stmt.executeUpdate();
            logger.debug("删除超过最大数量的旧记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除旧记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int clearAll() {
        String sql = "DELETE FROM clipboard_history";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int result = stmt.executeUpdate();
            logger.debug("清空剪贴板历史，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("清空剪贴板历史失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public boolean existsByContent(String content, Long excludeId) {
        String sql;
        if (excludeId != null) {
            sql = "SELECT COUNT(*) FROM clipboard_history WHERE content = ? AND id != ?";
        } else {
            sql = "SELECT COUNT(*) FROM clipboard_history WHERE content = ?";
        }
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, content);
            if (excludeId != null) {
                stmt.setLong(2, excludeId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查内容是否存在失败: {}", e.getMessage());
        }
        return false;
    }

    @Override
    public List<ClipboardHistory> findRecentlyUsed(int limit) {
        String sql = "SELECT * FROM clipboard_history ORDER BY last_use_time DESC LIMIT ?";
        List<ClipboardHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询最近使用的剪贴板历史失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM clipboard_history";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("统计剪贴板历史数量失败: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public boolean exists(Long id) {
        String sql = "SELECT COUNT(*) FROM clipboard_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查剪贴板历史是否存在失败: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 将ResultSet映射为实体对象
     */
    private ClipboardHistory mapResultSetToEntity(ResultSet rs) throws SQLException {
        ClipboardHistory entity = new ClipboardHistory();
        entity.setId(rs.getLong("id"));
        entity.setContent(rs.getString("content"));
        entity.setContentType(rs.getString("content_type"));
        entity.setSource(rs.getString("source"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setLastUseTime(rs.getTimestamp("last_use_time"));
        entity.setUseCount(rs.getInt("use_count"));
        entity.setIsFavorite(rs.getInt("is_favorite") == 1);
        return entity;
    }
}
