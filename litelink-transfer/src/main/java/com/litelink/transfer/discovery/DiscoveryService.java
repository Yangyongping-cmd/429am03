package com.litelink.transfer.discovery;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import com.litelink.core.util.JsonUtil;
import com.litelink.core.util.NetworkUtil;
import com.litelink.core.util.StringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 设备发现服务
 * 用于在同一网络中发现其他LiteLink设备
 */
public class DiscoveryService {

    private static final Logger logger = LogManager.getLogger(DiscoveryService.class);

    private final AppConfig config;
    private final String deviceId;
    private final String deviceName;

    // 已发现的设备列表
    private final Map<String, DeviceInfo> discoveredDevices = new ConcurrentHashMap<>();

    // 发现监听器
    private final List<DiscoveryListener> listeners = new ArrayList<>();

    // UDP Socket用于发现
    private DatagramSocket discoverySocket;

    // 发现线程
    private Thread discoveryThread;
    private volatile boolean running = false;

    // 定时任务执行器
    private ScheduledExecutorService scheduler;

    public DiscoveryService() {
        this.config = AppConfig.getInstance();
        this.deviceId = StringUtil.uuid();
        this.deviceName = config.getDeviceName();
    }

    /**
     * 启动发现服务
     */
    public void start() {
        if (running) {
            logger.info("发现服务已在运行");
            return;
        }

        try {
            // 创建UDP Socket，设置为可重用地址
            discoverySocket = new DatagramSocket(null);
            discoverySocket.setReuseAddress(true);
            discoverySocket.setBroadcast(true);
            discoverySocket.bind(new InetSocketAddress(config.getDiscoveryPort()));

            running = true;

            // 启动发现监听线程
            discoveryThread = new Thread(this::listenForDiscovery, "Discovery-Listener");
            discoveryThread.setDaemon(true);
            discoveryThread.start();

            // 启动定时任务，定期广播发现请求和清理超时设备
            scheduler = Executors.newSingleThreadScheduledExecutor();
            // 每5秒广播一次发现请求
            scheduler.scheduleAtFixedRate(this::broadcastDiscovery, 0, 5, TimeUnit.SECONDS);
            // 每10秒清理一次超时设备
            scheduler.scheduleAtFixedRate(this::cleanupTimeoutDevices, 10, 10, TimeUnit.SECONDS);

            logger.info("发现服务已启动，设备ID: {}, 设备名称: {}", deviceId, deviceName);
        } catch (SocketException e) {
            logger.error("启动发现服务失败: {}", e.getMessage());
            throw new RuntimeException("无法启动发现服务", e);
        }
    }

    /**
     * 停止发现服务
     */
    public void stop() {
        running = false;

        // 关闭定时任务
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // 关闭Socket
        if (discoverySocket != null && !discoverySocket.isClosed()) {
            discoverySocket.close();
        }

        // 等待线程结束
        if (discoveryThread != null && discoveryThread.isAlive()) {
            try {
                discoveryThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        discoveredDevices.clear();
        logger.info("发现服务已停止");
    }

    /**
     * 监听发现消息
     */
    private void listenForDiscovery() {
        byte[] buffer = new byte[4096];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        while (running) {
            try {
                discoverySocket.receive(packet);

                String json = new String(packet.getData(), packet.getOffset(), packet.getLength(), "UTF-8");
                DiscoveryMessage message = JsonUtil.fromJson(json, DiscoveryMessage.class);

                if (message != null) {
                    // 忽略自己发送的消息
                    if (deviceId.equals(message.getDeviceId())) {
                        continue;
                    }

                    handleDiscoveryMessage(message, packet.getAddress());
                }

            } catch (IOException e) {
                if (running) {
                    logger.error("接收发现消息失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 处理发现消息
     */
    private void handleDiscoveryMessage(DiscoveryMessage message, InetAddress senderAddress) {
        logger.debug("收到发现消息: {}", message);

        String senderIp = message.getDeviceIp();
        if (StringUtil.isEmpty(senderIp)) {
            senderIp = senderAddress.getHostAddress();
        }

        // 验证验证码（可选验证，同一网络下的设备可以设置相同的验证码）
        if (!verifyDiscoveryMessage(message)) {
            logger.warn("验证码验证失败，忽略来自 {} 的发现消息", senderIp);
            return;
        }

        if (message.isDiscoveryRequest()) {
            // 收到发现请求，发送响应
            sendDiscoveryResponse(senderIp, message.getDiscoveryPort());
        } else if (message.isDiscoveryResponse()) {
            // 收到发现响应，更新设备列表
            updateDiscoveredDevice(message, senderIp);
        }
    }

    /**
     * 验证发现消息的验证码
     */
    private boolean verifyDiscoveryMessage(DiscoveryMessage message) {
        // 如果没有验证码或验证码为空，允许通过（兼容旧版本）
        String receivedCode = message.getVerificationCode();
        if (StringUtil.isEmpty(receivedCode)) {
            logger.debug("收到无验证码的消息，允许通过（兼容模式）");
            return true;
        }

        // 获取本地验证码进行验证
        String localCode = config.getVerificationCode();
        
        // 如果本地验证码也为空，说明未配置验证码，允许所有设备
        if (StringUtil.isEmpty(localCode)) {
            return true;
        }

        // 验证码验证（支持大小写不敏感）
        boolean valid = localCode.equalsIgnoreCase(receivedCode);
        if (!valid) {
            logger.warn("验证码不匹配: 期望 {}, 收到 {}", localCode, receivedCode);
        }
        return valid;
    }

    /**
     * 广播发现请求
     */
    private void broadcastDiscovery() {
        try {
            String localIp = NetworkUtil.getLocalIpAddress();
            String verificationCode = config.getVerificationCode();
            DiscoveryMessage request = DiscoveryMessage.createDiscoveryRequest(
                    deviceId,
                    deviceName,
                    localIp,
                    config.getTransferPort(),
                    config.getDiscoveryPort(),
                    verificationCode
            );

            String json = JsonUtil.toJson(request);
            if (json == null) {
                return;
            }

            byte[] data = json.getBytes("UTF-8");

            // 发送到广播地址
            String broadcastAddress = "255.255.255.255";
            sendDatagram(data, broadcastAddress, config.getDiscoveryPort());

            // 也可以发送到各个子网的广播地址
            List<String> localIps = NetworkUtil.getLocalIpAddresses();
            for (String ip : localIps) {
                // 简单地将最后一位改为255作为广播地址
                String[] parts = ip.split("\\.");
                if (parts.length == 4) {
                    String subnetBroadcast = parts[0] + "." + parts[1] + "." + parts[2] + ".255";
                    if (!subnetBroadcast.equals(broadcastAddress)) {
                        sendDatagram(data, subnetBroadcast, config.getDiscoveryPort());
                    }
                }
            }

            logger.debug("已广播发现请求");
        } catch (Exception e) {
            logger.error("广播发现请求失败: {}", e.getMessage());
        }
    }

    /**
     * 发送发现响应
     */
    private void sendDiscoveryResponse(String targetIp, int targetPort) {
        try {
            String localIp = NetworkUtil.getLocalIpAddress();
            String verificationCode = config.getVerificationCode();
            DiscoveryMessage response = DiscoveryMessage.createDiscoveryResponse(
                    deviceId,
                    deviceName,
                    localIp,
                    config.getTransferPort(),
                    config.getDiscoveryPort(),
                    verificationCode
            );

            String json = JsonUtil.toJson(response);
            if (json == null) {
                return;
            }

            byte[] data = json.getBytes("UTF-8");
            sendDatagram(data, targetIp, targetPort);

            logger.debug("已发送发现响应到: {}:{}", targetIp, targetPort);
        } catch (Exception e) {
            logger.error("发送发现响应失败: {}", e.getMessage());
        }
    }

    /**
     * 发送UDP数据报
     */
    private void sendDatagram(byte[] data, String targetIp, int targetPort) throws IOException {
        InetAddress address = InetAddress.getByName(targetIp);
        DatagramPacket packet = new DatagramPacket(data, data.length, address, targetPort);
        discoverySocket.send(packet);
    }

    /**
     * 更新已发现的设备
     */
    private void updateDiscoveredDevice(DiscoveryMessage message, String senderIp) {
        String key = message.getDeviceId();
        DeviceInfo existingDevice = discoveredDevices.get(key);

        if (existingDevice == null) {
            // 新设备
            DeviceInfo newDevice = new DeviceInfo(message);
            if (StringUtil.isEmpty(newDevice.getDeviceIp())) {
                newDevice.setDeviceIp(senderIp);
            }
            discoveredDevices.put(key, newDevice);
            logger.info("发现新设备: {}", newDevice.getDisplayName());

            // 通知监听器
            notifyDeviceDiscovered(newDevice);
        } else {
            // 更新现有设备
            existingDevice.update(message);
            if (StringUtil.isEmpty(existingDevice.getDeviceIp())) {
                existingDevice.setDeviceIp(senderIp);
            }
            logger.debug("更新设备信息: {}", existingDevice.getDisplayName());

            // 通知监听器
            notifyDeviceUpdated(existingDevice);
        }
    }

    /**
     * 清理超时设备
     */
    private void cleanupTimeoutDevices() {
        Iterator<Map.Entry<String, DeviceInfo>> iterator = discoveredDevices.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, DeviceInfo> entry = iterator.next();
            DeviceInfo device = entry.getValue();

            if (device.isTimeout()) {
                if (device.isOnline()) {
                    // 标记为离线
                    device.setOnline(false);
                    logger.info("设备离线: {}", device.getDisplayName());
                    notifyDeviceOffline(device);
                } else {
                    // 超过一定时间后移除（5分钟）
                    long offlineTime = 5 * 60 * 1000;
                    if ((System.currentTimeMillis() - device.getLastSeenTime()) > offlineTime) {
                        iterator.remove();
                        logger.info("移除离线设备: {}", device.getDisplayName());
                        notifyDeviceRemoved(device);
                    }
                }
            }
        }
    }

    /**
     * 获取所有已发现的设备
     */
    public List<DeviceInfo> getDiscoveredDevices() {
        List<DeviceInfo> devices = new ArrayList<>(discoveredDevices.values());
        Collections.sort(devices);
        return devices;
    }

    /**
     * 获取在线设备
     */
    public List<DeviceInfo> getOnlineDevices() {
        List<DeviceInfo> onlineDevices = new ArrayList<>();
        for (DeviceInfo device : discoveredDevices.values()) {
            if (device.isOnline()) {
                onlineDevices.add(device);
            }
        }
        Collections.sort(onlineDevices);
        return onlineDevices;
    }

    /**
     * 根据设备ID获取设备
     */
    public DeviceInfo getDeviceById(String deviceId) {
        return discoveredDevices.get(deviceId);
    }

    /**
     * 添加发现监听器
     */
    public void addDiscoveryListener(DiscoveryListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    /**
     * 移除发现监听器
     */
    public void removeDiscoveryListener(DiscoveryListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    // 通知方法

    private void notifyDeviceDiscovered(DeviceInfo device) {
        synchronized (listeners) {
            for (DiscoveryListener listener : listeners) {
                listener.onDeviceDiscovered(device);
            }
        }
    }

    private void notifyDeviceUpdated(DeviceInfo device) {
        synchronized (listeners) {
            for (DiscoveryListener listener : listeners) {
                listener.onDeviceUpdated(device);
            }
        }
    }

    private void notifyDeviceOffline(DeviceInfo device) {
        synchronized (listeners) {
            for (DiscoveryListener listener : listeners) {
                listener.onDeviceOffline(device);
            }
        }
    }

    private void notifyDeviceRemoved(DeviceInfo device) {
        synchronized (listeners) {
            for (DiscoveryListener listener : listeners) {
                listener.onDeviceRemoved(device);
            }
        }
    }

    // Getter方法

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public boolean isRunning() {
        return running;
    }
}
