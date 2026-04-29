package com.litelink.transfer;

import com.litelink.transfer.discovery.DeviceInfo;

import java.io.File;
import java.io.Serializable;

/**
 * 传输会话类
 * 表示一个正在进行中的文件/文本传输会话
 */
public class TransferSession implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 传输方向：发送
     */
    public static final String DIRECTION_SEND = "SEND";

    /**
     * 传输方向：接收
     */
    public static final String DIRECTION_RECEIVE = "RECEIVE";

    /**
     * 传输状态：等待中
     */
    public static final String STATUS_PENDING = "PENDING";

    /**
     * 传输状态：传输中
     */
    public static final String STATUS_TRANSFERRING = "TRANSFERRING";

    /**
     * 传输状态：已完成
     */
    public static final String STATUS_COMPLETED = "COMPLETED";

    /**
     * 传输状态：已取消
     */
    public static final String STATUS_CANCELLED = "CANCELLED";

    /**
     * 传输状态：失败
     */
    public static final String STATUS_FAILED = "FAILED";

    // 会话属性
    private String transferId;
    private DeviceInfo deviceInfo;
    private String fileName;
    private long fileSize;
    private String direction;
    private String savePath;
    private int totalChunks;
    private int receivedChunks;
    private String status;
    private long startTime;
    private long endTime;
    private String errorMessage;

    // 传输进度
    private volatile long bytesTransferred;
    private volatile int progress;

    // 取消标志
    private volatile boolean cancelled;

    public TransferSession() {
        this.status = STATUS_PENDING;
        this.startTime = System.currentTimeMillis();
        this.cancelled = false;
        this.bytesTransferred = 0;
        this.progress = 0;
        this.receivedChunks = 0;
    }

    public TransferSession(String transferId, DeviceInfo deviceInfo, String fileName, 
            long fileSize, String direction, String savePath, int totalChunks) {
        this();
        this.transferId = transferId;
        this.deviceInfo = deviceInfo;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.direction = direction;
        this.savePath = savePath;
        this.totalChunks = totalChunks;
    }

    /**
     * 取消传输
     */
    public void cancel(String reason) {
        this.cancelled = true;
        this.status = STATUS_CANCELLED;
        this.endTime = System.currentTimeMillis();
        this.errorMessage = reason;
    }

    /**
     * 标记传输开始
     */
    public void markStart() {
        this.status = STATUS_TRANSFERRING;
        this.startTime = System.currentTimeMillis();
    }

    /**
     * 标记传输完成
     */
    public void markComplete() {
        this.status = STATUS_COMPLETED;
        this.endTime = System.currentTimeMillis();
        this.bytesTransferred = fileSize;
        this.progress = 100;
    }

    /**
     * 标记传输失败
     */
    public void markFailed(String errorMessage) {
        this.status = STATUS_FAILED;
        this.endTime = System.currentTimeMillis();
        this.errorMessage = errorMessage;
    }

    /**
     * 更新进度
     */
    public void updateProgress(long bytesTransferred) {
        this.bytesTransferred = bytesTransferred;
        if (fileSize > 0) {
            this.progress = (int) ((bytesTransferred * 100) / fileSize);
        }
    }

    /**
     * 添加已接收的数据块
     */
    public void addReceivedChunk() {
        this.receivedChunks++;
    }

    /**
     * 获取传输耗时（毫秒）
     */
    public long getDuration() {
        if (endTime > 0) {
            return endTime - startTime;
        }
        return System.currentTimeMillis() - startTime;
    }

    /**
     * 获取传输速度（字节/秒）
     */
    public double getTransferSpeed() {
        long duration = getDuration();
        if (duration > 0 && bytesTransferred > 0) {
            return (bytesTransferred * 1000.0) / duration;
        }
        return 0;
    }

    /**
     * 获取剩余时间估算（毫秒）
     */
    public long getEstimatedRemainingTime() {
        double speed = getTransferSpeed();
        if (speed > 0 && bytesTransferred < fileSize) {
            long remainingBytes = fileSize - bytesTransferred;
            return (long) (remainingBytes / speed * 1000);
        }
        return 0;
    }

    /**
     * 判断是否为发送
     */
    public boolean isSend() {
        return DIRECTION_SEND.equals(direction);
    }

    /**
     * 判断是否为接收
     */
    public boolean isReceive() {
        return DIRECTION_RECEIVE.equals(direction);
    }

    /**
     * 判断是否传输中
     */
    public boolean isTransferring() {
        return STATUS_TRANSFERRING.equals(status);
    }

    /**
     * 判断是否已完成
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    /**
     * 判断是否已取消
     */
    public boolean isCancelled() {
        return cancelled || STATUS_CANCELLED.equals(status);
    }

    /**
     * 判断是否失败
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    // Getter 和 Setter 方法

    public String getTransferId() {
        return transferId;
    }

    public void setTransferId(String transferId) {
        this.transferId = transferId;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getSavePath() {
        return savePath;
    }

    public void setSavePath(String savePath) {
        this.savePath = savePath;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(int totalChunks) {
        this.totalChunks = totalChunks;
    }

    public int getReceivedChunks() {
        return receivedChunks;
    }

    public void setReceivedChunks(int receivedChunks) {
        this.receivedChunks = receivedChunks;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public long getBytesTransferred() {
        return bytesTransferred;
    }

    public void setBytesTransferred(long bytesTransferred) {
        this.bytesTransferred = bytesTransferred;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public String toString() {
        return "TransferSession{" +
                "transferId='" + transferId + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", direction='" + direction + '\'' +
                ", status='" + status + '\'' +
                ", progress=" + progress +
                '}';
    }
}
