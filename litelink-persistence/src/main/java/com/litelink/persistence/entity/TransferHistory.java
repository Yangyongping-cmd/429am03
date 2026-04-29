package com.litelink.persistence.entity;

import com.litelink.core.util.StringUtil;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 传输记录实体类
 */
public class TransferHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String transferId;
    private String type;
    private String direction;
    private String deviceName;
    private String deviceIp;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String status;
    private Integer progress;
    private Timestamp createTime;
    private Timestamp completeTime;

    // 传输类型
    public static final String TYPE_TEXT = "TEXT";
    public static final String TYPE_FILE = "FILE";
    public static final String TYPE_IMAGE = "IMAGE";

    // 传输方向
    public static final String DIRECTION_SEND = "SEND";
    public static final String DIRECTION_RECEIVE = "RECEIVE";

    // 传输状态
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_TRANSFERRING = "TRANSFERRING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public TransferHistory() {
        this.status = STATUS_PENDING;
        this.progress = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTransferId() {
        return transferId;
    }

    public void setTransferId(String transferId) {
        this.transferId = transferId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceIp() {
        return deviceIp;
    }

    public void setDeviceIp(String deviceIp) {
        this.deviceIp = deviceIp;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * 获取格式化的文件大小
     */
    public String getFormattedFileSize() {
        if (fileSize == null) {
            return "0 B";
        }
        return StringUtil.formatFileSize(fileSize);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(Timestamp completeTime) {
        this.completeTime = completeTime;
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
     * 判断是否为文本传输
     */
    public boolean isTextType() {
        return TYPE_TEXT.equals(type);
    }

    /**
     * 判断是否为文件传输
     */
    public boolean isFileType() {
        return TYPE_FILE.equals(type);
    }

    /**
     * 判断是否为图片传输
     */
    public boolean isImageType() {
        return TYPE_IMAGE.equals(type);
    }

    /**
     * 判断是否传输完成
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    /**
     * 判断是否传输失败
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    /**
     * 判断是否正在传输
     */
    public boolean isTransferring() {
        return STATUS_TRANSFERRING.equals(status);
    }

    /**
     * 判断是否已取消
     */
    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(status);
    }

    /**
     * 获取状态显示名称
     */
    public String getStatusDisplay() {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case STATUS_PENDING:
                return "等待中";
            case STATUS_TRANSFERRING:
                return "传输中";
            case STATUS_COMPLETED:
                return "已完成";
            case STATUS_FAILED:
                return "失败";
            case STATUS_CANCELLED:
                return "已取消";
            default:
                return status;
        }
    }

    /**
     * 获取传输类型显示名称
     */
    public String getTypeDisplay() {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case TYPE_TEXT:
                return "文本";
            case TYPE_FILE:
                return "文件";
            case TYPE_IMAGE:
                return "图片";
            default:
                return type;
        }
    }

    /**
     * 获取传输方向显示名称
     */
    public String getDirectionDisplay() {
        if (direction == null) {
            return "未知";
        }
        return DIRECTION_SEND.equals(direction) ? "发送" : "接收";
    }

    @Override
    public String toString() {
        return "TransferHistory{" +
                "id=" + id +
                ", transferId='" + transferId + '\'' +
                ", type='" + type + '\'' +
                ", direction='" + direction + '\'' +
                ", deviceName='" + deviceName + '\'' +
                ", deviceIp='" + deviceIp + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", status='" + status + '\'' +
                ", progress=" + progress +
                ", createTime=" + createTime +
                '}';
    }
}
