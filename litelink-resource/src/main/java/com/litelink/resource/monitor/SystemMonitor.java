package com.litelink.resource.monitor;

import com.litelink.core.util.StringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 系统资源监控器
 * 监控CPU、内存、磁盘等系统资源使用情况
 */
public class SystemMonitor {

    private static final Logger logger = LogManager.getLogger(SystemMonitor.class);

    // 监控监听器列表
    private final List<MonitorListener> listeners = new ArrayList<>();

    // 定时任务执行器
    private ScheduledExecutorService scheduler;

    // 运行状态
    private volatile boolean running = false;

    // 监控间隔（毫秒）
    private long interval = 2000;

    // 历史记录
    private final List<ResourceSnapshot> history = new ArrayList<>();
    private static final int MAX_HISTORY = 100;

    /**
     * 资源快照
     */
    public static class ResourceSnapshot {
        private long timestamp;
        private double cpuUsage;
        private long memoryUsed;
        private long memoryTotal;
        private long memoryMax;
        private List<DiskInfo> diskInfos;
        private int activeProcessCount;

        public ResourceSnapshot() {
            this.timestamp = System.currentTimeMillis();
        }

        public long getTimestamp() {
            return timestamp;
        }

        public double getCpuUsage() {
            return cpuUsage;
        }

        public void setCpuUsage(double cpuUsage) {
            this.cpuUsage = cpuUsage;
        }

        public String getCpuUsagePercent() {
            return String.format("%.1f%%", cpuUsage * 100);
        }

        public long getMemoryUsed() {
            return memoryUsed;
        }

        public void setMemoryUsed(long memoryUsed) {
            this.memoryUsed = memoryUsed;
        }

        public long getMemoryTotal() {
            return memoryTotal;
        }

        public void setMemoryTotal(long memoryTotal) {
            this.memoryTotal = memoryTotal;
        }

        public long getMemoryMax() {
            return memoryMax;
        }

        public void setMemoryMax(long memoryMax) {
            this.memoryMax = memoryMax;
        }

        public double getMemoryUsagePercent() {
            if (memoryTotal > 0) {
                return (double) memoryUsed / memoryTotal;
            }
            return 0;
        }

        public String getMemoryUsagePercentFormatted() {
            return String.format("%.1f%%", getMemoryUsagePercent() * 100);
        }

        public String getMemoryUsedFormatted() {
            return StringUtil.formatFileSize(memoryUsed);
        }

        public String getMemoryTotalFormatted() {
            return StringUtil.formatFileSize(memoryTotal);
        }

        public List<DiskInfo> getDiskInfos() {
            return diskInfos;
        }

        public void setDiskInfos(List<DiskInfo> diskInfos) {
            this.diskInfos = diskInfos;
        }

        public int getActiveProcessCount() {
            return activeProcessCount;
        }

        public void setActiveProcessCount(int activeProcessCount) {
            this.activeProcessCount = activeProcessCount;
        }
    }

    /**
     * 磁盘信息
     */
    public static class DiskInfo {
        private String driveLetter;
        private String displayName;
        private long totalSpace;
        private long freeSpace;
        private long usableSpace;

        public DiskInfo(String driveLetter) {
            this.driveLetter = driveLetter;
        }

        public String getDriveLetter() {
            return driveLetter;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public long getTotalSpace() {
            return totalSpace;
        }

        public void setTotalSpace(long totalSpace) {
            this.totalSpace = totalSpace;
        }

        public long getFreeSpace() {
            return freeSpace;
        }

        public void setFreeSpace(long freeSpace) {
            this.freeSpace = freeSpace;
        }

        public long getUsableSpace() {
            return usableSpace;
        }

        public void setUsableSpace(long usableSpace) {
            this.usableSpace = usableSpace;
        }

        public long getUsedSpace() {
            return totalSpace - freeSpace;
        }

        public double getUsagePercent() {
            if (totalSpace > 0) {
                return (double) getUsedSpace() / totalSpace;
            }
            return 0;
        }

        public String getUsagePercentFormatted() {
            return String.format("%.1f%%", getUsagePercent() * 100);
        }

        public String getTotalSpaceFormatted() {
            return StringUtil.formatFileSize(totalSpace);
        }

        public String getFreeSpaceFormatted() {
            return StringUtil.formatFileSize(freeSpace);
        }

        public String getUsedSpaceFormatted() {
            return StringUtil.formatFileSize(getUsedSpace());
        }
    }

    /**
     * 启动监控
     */
    public void start() {
        if (running) {
            logger.info("系统监控已在运行");
            return;
        }

        running = true;
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::monitor, 0, interval, TimeUnit.MILLISECONDS);

        logger.info("系统监控已启动，监控间隔: {}ms", interval);
    }

    /**
     * 停止监控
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

        logger.info("系统监控已停止");
    }

    /**
     * 执行监控
     */
    private void monitor() {
        try {
            ResourceSnapshot snapshot = takeSnapshot();

            // 添加到历史记录
            synchronized (history) {
                history.add(snapshot);
                if (history.size() > MAX_HISTORY) {
                    history.remove(0);
                }
            }

            // 通知监听器
            notifyMonitorUpdate(snapshot);

        } catch (Exception e) {
            logger.error("监控执行失败: {}", e.getMessage());
        }
    }

    /**
     * 拍摄资源快照
     */
    public ResourceSnapshot takeSnapshot() {
        ResourceSnapshot snapshot = new ResourceSnapshot();

        // CPU使用率
        snapshot.setCpuUsage(getCpuUsage());

        // 内存使用
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        snapshot.setMemoryUsed(heapUsage.getUsed());
        snapshot.setMemoryTotal(heapUsage.getCommitted());
        snapshot.setMemoryMax(heapUsage.getMax());

        // 磁盘信息
        snapshot.setDiskInfos(getDiskInfos());

        // 活跃进程数（简化）
        snapshot.setActiveProcessCount(getActiveProcessCount());

        return snapshot;
    }

    /**
     * 获取CPU使用率
     */
    public double getCpuUsage() {
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

            // 尝试使用扩展方法（如果可用）
            try {
                // Java 9+ 的方法
                if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                    com.sun.management.OperatingSystemMXBean sunOsBean = 
                            (com.sun.management.OperatingSystemMXBean) osBean;
                    double load = sunOsBean.getSystemCpuLoad();
                    if (load >= 0) {
                        return load;
                    }
                }
            } catch (Exception e) {
                // 忽略，使用其他方法
            }

            // 回退到系统负载平均值
            double load = osBean.getSystemLoadAverage();
            int processors = osBean.getAvailableProcessors();
            if (load > 0 && processors > 0) {
                return load / processors;
            }

        } catch (Exception e) {
            logger.debug("获取CPU使用率失败: {}", e.getMessage());
        }

        return -1; // 无法获取
    }

    /**
     * 获取内存信息
     */
    public MemoryUsage getHeapMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        return memoryBean.getHeapMemoryUsage();
    }

    /**
     * 获取非堆内存信息
     */
    public MemoryUsage getNonHeapMemoryUsage() {
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        return memoryBean.getNonHeapMemoryUsage();
    }

    /**
     * 获取磁盘信息
     */
    public List<DiskInfo> getDiskInfos() {
        List<DiskInfo> diskInfos = new ArrayList<>();

        try {
            // Windows系统
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                File[] roots = File.listRoots();
                if (roots != null) {
                    for (File root : roots) {
                        try {
                            if (root.exists()) {
                                DiskInfo info = new DiskInfo(root.getAbsolutePath());
                                info.setDisplayName(root.getAbsolutePath());
                                info.setTotalSpace(root.getTotalSpace());
                                info.setFreeSpace(root.getFreeSpace());
                                info.setUsableSpace(root.getUsableSpace());
                                diskInfos.add(info);
                            }
                        } catch (Exception e) {
                            // 忽略无法访问的驱动器
                        }
                    }
                }
            } else {
                // Unix/Linux/Mac系统
                File root = new File("/");
                if (root.exists()) {
                    DiskInfo info = new DiskInfo("/");
                    info.setDisplayName("系统盘");
                    info.setTotalSpace(root.getTotalSpace());
                    info.setFreeSpace(root.getFreeSpace());
                    info.setUsableSpace(root.getUsableSpace());
                    diskInfos.add(info);
                }

                // 检查用户主目录
                File userHome = new File(System.getProperty("user.home"));
                if (userHome.exists()) {
                    DiskInfo info = new DiskInfo(userHome.getAbsolutePath());
                    info.setDisplayName("用户目录");
                    info.setTotalSpace(userHome.getTotalSpace());
                    info.setFreeSpace(userHome.getFreeSpace());
                    info.setUsableSpace(userHome.getUsableSpace());
                    diskInfos.add(info);
                }
            }
        } catch (Exception e) {
            logger.error("获取磁盘信息失败: {}", e.getMessage());
        }

        return diskInfos;
    }

    /**
     * 获取活跃进程数（简化实现）
     */
    private int getActiveProcessCount() {
        try {
            // 简化实现，使用可用处理器数作为参考
            return Runtime.getRuntime().availableProcessors() * 2;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * 获取当前快照
     */
    public ResourceSnapshot getCurrentSnapshot() {
        synchronized (history) {
            if (!history.isEmpty()) {
                return history.get(history.size() - 1);
            }
        }
        return takeSnapshot();
    }

    /**
     * 获取历史记录
     */
    public List<ResourceSnapshot> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    /**
     * 获取最近的历史记录
     */
    public List<ResourceSnapshot> getRecentHistory(int count) {
        synchronized (history) {
            int start = Math.max(0, history.size() - count);
            return new ArrayList<>(history.subList(start, history.size()));
        }
    }

    /**
     * 清除历史记录
     */
    public void clearHistory() {
        synchronized (history) {
            history.clear();
        }
    }

    /**
     * 获取JVM总内存
     */
    public long getJvmTotalMemory() {
        return Runtime.getRuntime().totalMemory();
    }

    /**
     * 获取JVM空闲内存
     */
    public long getJvmFreeMemory() {
        return Runtime.getRuntime().freeMemory();
    }

    /**
     * 获取JVM最大内存
     */
    public long getJvmMaxMemory() {
        return Runtime.getRuntime().maxMemory();
    }

    /**
     * 获取JVM已使用内存
     */
    public long getJvmUsedMemory() {
        return getJvmTotalMemory() - getJvmFreeMemory();
    }

    /**
     * 获取格式化的JVM内存信息
     */
    public String getJvmMemoryInfo() {
        long total = getJvmTotalMemory();
        long free = getJvmFreeMemory();
        long max = getJvmMaxMemory();
        long used = total - free;

        return String.format("已用: %s / 已分配: %s / 最大: %s",
                StringUtil.formatFileSize(used),
                StringUtil.formatFileSize(total),
                StringUtil.formatFileSize(max));
    }

    // 通知方法

    private void notifyMonitorUpdate(ResourceSnapshot snapshot) {
        synchronized (listeners) {
            for (MonitorListener listener : listeners) {
                try {
                    listener.onMonitorUpdate(snapshot);
                } catch (Exception e) {
                    logger.error("通知监听器失败: {}", e.getMessage());
                }
            }
        }
    }

    // 添加/移除监听器

    public void addMonitorListener(MonitorListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    public void removeMonitorListener(MonitorListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    // Getter/Setter 方法

    public boolean isRunning() {
        return running;
    }

    public long getInterval() {
        return interval;
    }

    public void setInterval(long interval) {
        this.interval = interval;
    }

    /**
     * 监控监听器接口
     */
    public interface MonitorListener {
        void onMonitorUpdate(ResourceSnapshot snapshot);
    }
}
