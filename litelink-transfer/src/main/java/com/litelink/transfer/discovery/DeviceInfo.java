package com.litelink.transfer.discovery;

import java.io.Serializable;

/**
 * 设备信息类
 * 表示网络中发现的设备
 */
public class DeviceInfo implements Serializable, Comparable<DeviceInfo> {

    private static final long serialVersionUID = 1L;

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
     * 最后发现时间戳
     */
    private long lastSeenTime;

    /**
     * 发现次数
     */
    private int discoveryCount;

    /**
     * 是否在线
     */
    private boolean online;

    public DeviceInfo() {
        this.lastSeenTime = System.currentTimeMillis();
        this.discoveryCount = 1;
        this.online = true;
    }

    public DeviceInfo(DiscoveryMessage message) {
        this.deviceId = message.getDeviceId();
        this.deviceName = message.getDeviceName();
        this.deviceIp = message.getDeviceIp();
        this.transferPort = message.getTransferPort();
        this.discoveryPort = message.getDiscoveryPort();
        this.lastSeenTime = System.currentTimeMillis();
        this.discoveryCount = 1;
        this.online = true;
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

    public long getLastSeenTime() {
        return lastSeenTime;
    }

    public void setLastSeenTime(long lastSeenTime) {
        this.lastSeenTime = lastSeenTime;
    }

    public int getDiscoveryCount() {
        return discoveryCount;
    }

    public void setDiscoveryCount(int discoveryCount) {
        this.discoveryCount = discoveryCount;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    /**
     * 更新发现信息
     */
    public void update(DiscoveryMessage message) {
        this.deviceName = message.getDeviceName();
        this.deviceIp = message.getDeviceIp();
        this.transferPort = message.getTransferPort();
        this.discoveryPort = message.getDiscoveryPort();
        this.lastSeenTime = System.currentTimeMillis();
        this.discoveryCount++;
        this.online = true;
    }

    /**
     * 获取显示名称
     */
    public String getDisplayName() {
        if (deviceName != null && !deviceName.isEmpty()) {
            return deviceName;
        }
        return deviceIp;
    }

    /**
     * 获取连接地址
     */
    public String getConnectAddress() {
        return deviceIp + ":" + transferPort;
    }

    /**
     * 判断是否超时（超过30秒未发现视为超时）
     */
    public boolean isTimeout() {
        long timeout = 30 * 1000; // 30秒超时
        return (System.currentTimeMillis() - lastSeenTime) > timeout;
    }

    /**
     * 比较方法（按最后发现时间倒序）
     */
    @Override
    public int compareTo(DeviceInfo other) {
        if (other == null) {
            return 1;
        }
        // 在线的排在前面
        if (this.online != other.online) {
            return this.online ? -1 : 1;
        }
        // 按最后发现时间倒序
        return Long.compare(other.lastSeenTime, this.lastSeenTime);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        DeviceInfo that = (DeviceInfo) obj;
        return deviceId != null ? deviceId.equals(that.deviceId) : that.deviceId == null;
    }

    @Override
    public int hashCode() {
        return deviceId != null ? deviceId.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "DeviceInfo{" +
                "deviceId='" + deviceId + '\'' +
                ", deviceName='" + deviceName + '\'' +
                ", deviceIp='" + deviceIp + '\'' +
                ", transferPort=" + transferPort +
                ", discoveryPort=" + discoveryPort +
                ", lastSeenTime=" + lastSeenTime +
                ", discoveryCount=" + discoveryCount +
                ", online=" + online +
                '}';
    }
}
