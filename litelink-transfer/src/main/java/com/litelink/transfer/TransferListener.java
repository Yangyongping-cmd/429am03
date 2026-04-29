package com.litelink.transfer;

import com.litelink.transfer.discovery.DeviceInfo;
import java.io.File;

/**
 * 传输监听器接口
 * 用于监听传输过程中的各种事件
 */
public interface TransferListener {

    /**
     * 接收到连接请求时调用
     * @param deviceInfo 发送方设备信息
     * @return true 接受连接，false 拒绝连接
     */
    boolean onConnectionRequest(DeviceInfo deviceInfo);

    /**
     * 连接建立成功时调用
     * @param deviceInfo 连接的设备信息
     */
    void onConnected(DeviceInfo deviceInfo);

    /**
     * 连接断开时调用
     * @param deviceInfo 断开的设备信息
     * @param reason 断开原因
     */
    void onDisconnected(DeviceInfo deviceInfo, String reason);

    /**
     * 接收到文件传输请求时调用
     * @param deviceInfo 发送方设备信息
     * @param fileName 文件名
     * @param fileSize 文件大小（字节）
     * @param fileType 文件类型
     * @return true 接受传输，false 拒绝传输
     */
    boolean onFileTransferRequest(DeviceInfo deviceInfo, String fileName, long fileSize, String fileType);

    /**
     * 接收到文本消息时调用
     * @param deviceInfo 发送方设备信息
     * @param content 文本内容
     */
    void onTextReceived(DeviceInfo deviceInfo, String content);

    /**
     * 传输开始时调用
     * @param transferId 传输ID
     * @param deviceInfo 设备信息
     * @param fileName 文件名（文本传输时可为null）
     * @param totalSize 总大小
     * @param direction 方向（SEND/RECEIVE）
     */
    void onTransferStart(String transferId, DeviceInfo deviceInfo, String fileName, long totalSize, String direction);

    /**
     * 传输进度更新时调用
     * @param transferId 传输ID
     * @param progress 进度（0-100）
     * @param bytesTransferred 已传输字节数
     * @param bytesTotal 总字节数
     */
    void onTransferProgress(String transferId, int progress, long bytesTransferred, long bytesTotal);

    /**
     * 传输完成时调用
     * @param transferId 传输ID
     * @param deviceInfo 设备信息
     * @param file 接收的文件（文本传输时可为null）
     * @param success 是否成功
     * @param message 结果消息
     */
    void onTransferComplete(String transferId, DeviceInfo deviceInfo, File file, boolean success, String message);

    /**
     * 传输被取消时调用
     * @param transferId 传输ID
     * @param reason 取消原因
     */
    void onTransferCancelled(String transferId, String reason);

    /**
     * 传输出错时调用
     * @param transferId 传输ID
     * @param error 错误信息
     */
    void onTransferError(String transferId, String error);
}
