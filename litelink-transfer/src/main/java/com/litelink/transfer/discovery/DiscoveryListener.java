package com.litelink.transfer.discovery;

/**
 * 发现监听器接口
 * 用于监听设备发现事件
 */
public interface DiscoveryListener {

    /**
     * 发现新设备时调用
     * @param device 新发现的设备信息
     */
    void onDeviceDiscovered(DeviceInfo device);

    /**
     * 设备信息更新时调用
     * @param device 更新后的设备信息
     */
    void onDeviceUpdated(DeviceInfo device);

    /**
     * 设备离线时调用
     * @param device 离线的设备信息
     */
    void onDeviceOffline(DeviceInfo device);

    /**
     * 设备被移除时调用（长时间离线后）
     * @param device 被移除的设备信息
     */
    void onDeviceRemoved(DeviceInfo device);
}
