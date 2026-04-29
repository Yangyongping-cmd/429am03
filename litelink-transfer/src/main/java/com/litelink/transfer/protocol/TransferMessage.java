package com.litelink.transfer.protocol;

import java.io.Serializable;

/**
 * 传输消息类
 * 用于网络传输时的消息格式定义
 */
public class TransferMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     */
    private int messageType;

    /**
     * 消息ID（用于追踪传输）
     */
    private String messageId;

    /**
     * 发送方设备ID
     */
    private String senderId;

    /**
     * 发送方设备名称
     */
    private String senderName;

    /**
     * 接收方设备ID
     */
    private String receiverId;

    /**
     * 消息内容（文本消息）
     */
    private String content;

    /**
     * 文件名（文件/图片传输）
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private long fileSize;

    /**
     * 文件类型（IMAGE/FILE/TEXT）
     */
    private String fileType;

    /**
     * 数据块序号（用于文件分块传输）
     */
    private int chunkIndex;

    /**
     * 总块数
     */
    private int totalChunks;

    /**
     * 数据块大小
     */
    private int chunkSize;

    /**
     * 是否为最后一块
     */
    private boolean isLastChunk;

    /**
     * 文件MD5校验值
     */
    private String fileMd5;

    /**
     * 文件数据块（实际的二进制数据）
     */
    private byte[] chunkData;

    /**
     * 传输状态码
     */
    private int statusCode;

    /**
     * 状态消息
     */
    private String statusMessage;

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 协议版本
     */
    private String protocolVersion;

    public TransferMessage() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 创建文本消息
     */
    public static TransferMessage createTextMessage(String senderId, String senderName, String content) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(10); // TEXT
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setContent(content);
        message.setFileType("TEXT");
        return message;
    }

    /**
     * 创建文件传输请求
     */
    public static TransferMessage createFileRequest(String senderId, String senderName, 
            String fileName, long fileSize, String fileType, String fileMd5) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(20); // FILE_REQUEST
        message.setSenderId(senderId);
        message.setSenderName(senderName);
        message.setFileName(fileName);
        message.setFileSize(fileSize);
        message.setFileType(fileType);
        message.setFileMd5(fileMd5);
        return message;
    }

    /**
     * 创建文件传输响应
     */
    public static TransferMessage createFileResponse(String senderId, boolean accept, int totalChunks) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(21); // FILE_RESPONSE
        message.setSenderId(senderId);
        message.setStatusCode(accept ? 200 : 403);
        message.setStatusMessage(accept ? "接受" : "拒绝");
        message.setTotalChunks(totalChunks);
        return message;
    }

    /**
     * 创建文件数据块
     */
    public static TransferMessage createFileData(String senderId, int chunkIndex, int totalChunks, 
            boolean isLastChunk, byte[] chunkData, int chunkSize) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(22); // FILE_DATA
        message.setSenderId(senderId);
        message.setChunkIndex(chunkIndex);
        message.setTotalChunks(totalChunks);
        message.setLastChunk(isLastChunk);
        message.setChunkData(chunkData);
        message.setChunkSize(chunkSize);
        return message;
    }

    /**
     * 创建传输完成消息
     */
    public static TransferMessage createTransferComplete(String senderId, boolean success, String message) {
        TransferMessage msg = new TransferMessage();
        msg.setMessageType(23); // FILE_COMPLETE
        msg.setSenderId(senderId);
        msg.setStatusCode(success ? 200 : 500);
        msg.setStatusMessage(message);
        return msg;
    }

    /**
     * 创建图片消息
     */
    public static TransferMessage createImageMessage(String senderId, String senderName, 
            String fileName, long fileSize, String fileMd5) {
        TransferMessage message = createFileRequest(senderId, senderName, fileName, fileSize, "IMAGE", fileMd5);
        message.setMessageType(30); // IMAGE
        return message;
    }

    /**
     * 创建心跳消息
     */
    public static TransferMessage createHeartbeat(String senderId) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(90); // HEARTBEAT
        message.setSenderId(senderId);
        return message;
    }

    /**
     * 创建断开连接消息
     */
    public static TransferMessage createDisconnect(String senderId) {
        TransferMessage message = new TransferMessage();
        message.setMessageType(99); // DISCONNECT
        message.setSenderId(senderId);
        return message;
    }

    // Getter 和 Setter 方法

    public int getMessageType() {
        return messageType;
    }

    public void setMessageType(int messageType) {
        this.messageType = messageType;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public int getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(int totalChunks) {
        this.totalChunks = totalChunks;
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    public boolean isLastChunk() {
        return isLastChunk;
    }

    public void setLastChunk(boolean lastChunk) {
        isLastChunk = lastChunk;
    }

    public String getFileMd5() {
        return fileMd5;
    }

    public void setFileMd5(String fileMd5) {
        this.fileMd5 = fileMd5;
    }

    public byte[] getChunkData() {
        return chunkData;
    }

    public void setChunkData(byte[] chunkData) {
        this.chunkData = chunkData;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    /**
     * 判断是否为文本消息
     */
    public boolean isTextMessage() {
        return messageType == 10;
    }

    /**
     * 判断是否为文件传输请求
     */
    public boolean isFileRequest() {
        return messageType == 20;
    }

    /**
     * 判断是否为文件传输响应
     */
    public boolean isFileResponse() {
        return messageType == 21;
    }

    /**
     * 判断是否为文件数据
     */
    public boolean isFileData() {
        return messageType == 22;
    }

    /**
     * 判断是否为传输完成
     */
    public boolean isTransferComplete() {
        return messageType == 23;
    }

    /**
     * 判断是否为图片消息
     */
    public boolean isImageMessage() {
        return messageType == 30;
    }

    /**
     * 判断是否为心跳消息
     */
    public boolean isHeartbeat() {
        return messageType == 90;
    }

    /**
     * 判断是否为断开连接消息
     */
    public boolean isDisconnect() {
        return messageType == 99;
    }

    /**
     * 判断请求是否被接受
     */
    public boolean isAccepted() {
        return statusCode == 200;
    }

    @Override
    public String toString() {
        return "TransferMessage{" +
                "messageType=" + messageType +
                ", messageId='" + messageId + '\'' +
                ", senderId='" + senderId + '\'' +
                ", senderName='" + senderName + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", fileType='" + fileType + '\'' +
                ", chunkIndex=" + chunkIndex +
                ", totalChunks=" + totalChunks +
                ", statusCode=" + statusCode +
                ", timestamp=" + timestamp +
                '}';
    }
}
