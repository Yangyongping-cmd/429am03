package com.litelink.transfer.discovery;

import java.io.Serializable;

/**
 * 发现消息类
 * 用于网络设备发现时的消息交换
 */
public class DiscoveryMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型：发现请求
     */
    public static final String TYPE_DISCOVERY = "DISCOVERY";

    /**
     * 消息类型：发现响应
     */
    public static final String TYPE_RESPONSE = "RESPONSE";

    /**
     * 消息类型
     */
    private String type;

    /**
     * 设备ID
     */
    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备IP地址
     */
    private String deviceIp;

    /**
     * 传输端口
     */
    private int transferPort;

    /**
     * 发现端口
     */
    private int discoveryPort;

    /**
     * 协议版本
     */
    private String protocolVersion;

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 验证码（用于设备身份验证）
     */
    private String verificationCode;

    public DiscoveryMessage() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 创建发现请求消息
     */
    public static DiscoveryMessage createDiscoveryRequest(String deviceId, String deviceName, 
            String deviceIp, int transferPort, int discoveryPort, String verificationCode) {
        DiscoveryMessage message = new DiscoveryMessage();
        message.setType(TYPE_DISCOVERY);
        message.setDeviceId(deviceId);
        message.setDeviceName(deviceName);
        message.setDeviceIp(deviceIp);
        message.setTransferPort(transferPort);
        message.setDiscoveryPort(discoveryPort);
        message.setVerificationCode(verificationCode);
        return message;
    }

    /**
     * 创建发现响应消息
     */
    public static DiscoveryMessage createDiscoveryResponse(String deviceId, String deviceName, 
            String deviceIp, int transferPort, int discoveryPort, String verificationCode) {
        DiscoveryMessage message = new DiscoveryMessage();
        message.setType(TYPE_RESPONSE);
        message.setDeviceId(deviceId);
        message.setDeviceName(deviceName);
        message.setDeviceIp(deviceIp);
        message.setTransferPort(transferPort);
        message.setDiscoveryPort(discoveryPort);
        message.setVerificationCode(verificationCode);
        return message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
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

    public int getTransferPort() {
        return transferPort;
    }

    public void setTransferPort(int transferPort) {
        this.transferPort = transferPort;
    }

    public int getDiscoveryPort() {
        return discoveryPort;
    }

    public void setDiscoveryPort(int discoveryPort) {
        this.discoveryPort = discoveryPort;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    /**
     * 判断是否为发现请求
     */
    public boolean isDiscoveryRequest() {
        return TYPE_DISCOVERY.equals(type);
    }

    /**
     * 判断是否为发现响应
     */
    public boolean isDiscoveryResponse() {
        return TYPE_RESPONSE.equals(type);
    }

    @Override
    public String toString() {
        return "DiscoveryMessage{" +
                "type='" + type + '\'' +
                ", deviceId='" + deviceId + '\'' +
                ", deviceName='" + deviceName + '\'' +
                ", deviceIp='" + deviceIp + '\'' +
                ", transferPort=" + transferPort +
                ", discoveryPort=" + discoveryPort +
                ", timestamp=" + timestamp +
                '}';
    }
}
