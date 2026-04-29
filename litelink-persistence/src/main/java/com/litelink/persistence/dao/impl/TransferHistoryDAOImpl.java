package com.litelink.persistence.dao.impl;

import com.litelink.persistence.dao.TransferHistoryDAO;
import com.litelink.persistence.db.DBConnectionManager;
import com.litelink.persistence.entity.TransferHistory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 传输记录数据访问实现类
 */
public class TransferHistoryDAOImpl implements TransferHistoryDAO {

    private static final Logger logger = LogManager.getLogger(TransferHistoryDAOImpl.class);

    private final DBConnectionManager connectionManager;

    public TransferHistoryDAOImpl() {
        this.connectionManager = DBConnectionManager.getInstance();
    }

    public TransferHistoryDAOImpl(DBConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Override
    public int insert(TransferHistory entity) {
        String sql = "INSERT INTO transfer_history (transfer_id, type, direction, device_name, device_ip, " +
                "file_name, file_path, file_size, status, progress) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, entity.getTransferId());
            stmt.setString(2, entity.getType());
            stmt.setString(3, entity.getDirection());
            stmt.setString(4, entity.getDeviceName());
            stmt.setString(5, entity.getDeviceIp());
            stmt.setString(6, entity.getFileName());
            stmt.setString(7, entity.getFilePath());
            stmt.setLong(8, entity.getFileSize() != null ? entity.getFileSize() : 0);
            stmt.setString(9, entity.getStatus() != null ? entity.getStatus() : TransferHistory.STATUS_PENDING);
            stmt.setInt(10, entity.getProgress() != null ? entity.getProgress() : 0);

            int result = stmt.executeUpdate();
            if (result > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        entity.setId(generatedKeys.getLong(1));
                    }
                }
            }
            logger.debug("插入传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("插入传输记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int update(TransferHistory entity) {
        String sql = "UPDATE transfer_history SET type = ?, direction = ?, device_name = ?, device_ip = ?, " +
                "file_name = ?, file_path = ?, file_size = ?, status = ?, progress = ? WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, entity.getType());
            stmt.setString(2, entity.getDirection());
            stmt.setString(3, entity.getDeviceName());
            stmt.setString(4, entity.getDeviceIp());
            stmt.setString(5, entity.getFileName());
            stmt.setString(6, entity.getFilePath());
            stmt.setLong(7, entity.getFileSize() != null ? entity.getFileSize() : 0);
            stmt.setString(8, entity.getStatus());
            stmt.setInt(9, entity.getProgress() != null ? entity.getProgress() : 0);
            stmt.setLong(10, entity.getId());

            int result = stmt.executeUpdate();
            logger.debug("更新传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("更新传输记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM transfer_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int result = stmt.executeUpdate();
            logger.debug("删除传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除传输记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public TransferHistory findById(Long id) {
        String sql = "SELECT * FROM transfer_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("查询传输记录失败: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public TransferHistory findByTransferId(String transferId) {
        String sql = "SELECT * FROM transfer_history WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, transferId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEntity(rs);
                }
            }
        } catch (SQLException e) {
            logger.error("按传输ID查询传输记录失败: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<TransferHistory> findAll() {
        String sql = "SELECT * FROM transfer_history ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToEntity(rs));
            }
        } catch (SQLException e) {
            logger.error("查询所有传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> findByPage(int page, int size) {
        int offset = page * size;
        String sql = "SELECT * FROM transfer_history ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<TransferHistory> list = new ArrayList<>();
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
            logger.error("分页查询传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> findByDirection(String direction) {
        String sql = "SELECT * FROM transfer_history WHERE direction = ? ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, direction);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按方向查询传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> findByStatus(String status) {
        String sql = "SELECT * FROM transfer_history WHERE status = ? ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按状态查询传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> findByType(String type) {
        String sql = "SELECT * FROM transfer_history WHERE type = ? ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按类型查询传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> search(String keyword) {
        String sql = "SELECT * FROM transfer_history WHERE file_name LIKE ? OR device_name LIKE ? OR device_ip LIKE ? ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");
            stmt.setString(3, "%" + keyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("搜索传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public int updateProgress(String transferId, int progress) {
        // 确保进度在0-100之间
        progress = Math.max(0, Math.min(100, progress));
        String sql = "UPDATE transfer_history SET progress = ? WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, progress);
            stmt.setString(2, transferId);
            int result = stmt.executeUpdate();
            logger.debug("更新传输进度，传输ID: {}, 进度: {}", transferId, progress);
            return result;
        } catch (SQLException e) {
            logger.error("更新传输进度失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int updateStatus(String transferId, String status) {
        String sql = "UPDATE transfer_history SET status = ? WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setString(2, transferId);
            int result = stmt.executeUpdate();
            logger.debug("更新传输状态，传输ID: {}, 状态: {}", transferId, status);
            return result;
        } catch (SQLException e) {
            logger.error("更新传输状态失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int markAsCompleted(String transferId) {
        String sql = "UPDATE transfer_history SET status = ?, progress = 100, complete_time = CURRENT_TIMESTAMP WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, TransferHistory.STATUS_COMPLETED);
            stmt.setString(2, transferId);
            int result = stmt.executeUpdate();
            logger.info("传输完成，传输ID: {}", transferId);
            return result;
        } catch (SQLException e) {
            logger.error("标记传输完成失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int markAsFailed(String transferId) {
        String sql = "UPDATE transfer_history SET status = ?, complete_time = CURRENT_TIMESTAMP WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, TransferHistory.STATUS_FAILED);
            stmt.setString(2, transferId);
            int result = stmt.executeUpdate();
            logger.info("传输失败，传输ID: {}", transferId);
            return result;
        } catch (SQLException e) {
            logger.error("标记传输失败失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int markAsCancelled(String transferId) {
        String sql = "UPDATE transfer_history SET status = ?, complete_time = CURRENT_TIMESTAMP WHERE transfer_id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, TransferHistory.STATUS_CANCELLED);
            stmt.setString(2, transferId);
            int result = stmt.executeUpdate();
            logger.info("传输已取消，传输ID: {}", transferId);
            return result;
        } catch (SQLException e) {
            logger.error("标记传输取消失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int deleteOlderThan(long timestamp) {
        String sql = "DELETE FROM transfer_history WHERE create_time < datetime(?, 'unixepoch')";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, timestamp / 1000); // SQLite使用秒级时间戳
            int result = stmt.executeUpdate();
            logger.debug("删除旧传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除旧传输记录失败: {}", e.getMessage());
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
        String sql = "DELETE FROM transfer_history WHERE id IN (" +
                "SELECT id FROM transfer_history ORDER BY create_time ASC LIMIT ?)";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deleteCount);
            int result = stmt.executeUpdate();
            logger.debug("删除超过最大数量的旧传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("删除旧传输记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public int clearAll() {
        String sql = "DELETE FROM transfer_history";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            int result = stmt.executeUpdate();
            logger.debug("清空传输记录，影响行数: {}", result);
            return result;
        } catch (SQLException e) {
            logger.error("清空传输记录失败: {}", e.getMessage());
            return 0;
        }
    }

    @Override
    public List<TransferHistory> findByTimeRange(long startTime, long endTime) {
        String sql = "SELECT * FROM transfer_history WHERE create_time >= datetime(?, 'unixepoch') " +
                "AND create_time <= datetime(?, 'unixepoch') ORDER BY create_time DESC";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, startTime / 1000);
            stmt.setLong(2, endTime / 1000);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("按时间范围查询传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<TransferHistory> findRecent(int limit) {
        String sql = "SELECT * FROM transfer_history ORDER BY create_time DESC LIMIT ?";
        List<TransferHistory> list = new ArrayList<>();
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEntity(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("查询最近传输记录失败: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public long countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM transfer_history WHERE status = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("按状态统计传输记录数量失败: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public long countByDirection(String direction) {
        String sql = "SELECT COUNT(*) FROM transfer_history WHERE direction = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, direction);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("按方向统计传输记录数量失败: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM transfer_history";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("统计传输记录数量失败: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public boolean exists(Long id) {
        String sql = "SELECT COUNT(*) FROM transfer_history WHERE id = ?";
        try (Connection conn = connectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("检查传输记录是否存在失败: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 将ResultSet映射为实体对象
     */
    private TransferHistory mapResultSetToEntity(ResultSet rs) throws SQLException {
        TransferHistory entity = new TransferHistory();
        entity.setId(rs.getLong("id"));
        entity.setTransferId(rs.getString("transfer_id"));
        entity.setType(rs.getString("type"));
        entity.setDirection(rs.getString("direction"));
        entity.setDeviceName(rs.getString("device_name"));
        entity.setDeviceIp(rs.getString("device_ip"));
        entity.setFileName(rs.getString("file_name"));
        entity.setFilePath(rs.getString("file_path"));
        entity.setFileSize(rs.getLong("file_size"));
        entity.setStatus(rs.getString("status"));
        entity.setProgress(rs.getInt("progress"));
        entity.setCreateTime(rs.getTimestamp("create_time"));
        entity.setCompleteTime(rs.getTimestamp("complete_time"));
        return entity;
    }
}
