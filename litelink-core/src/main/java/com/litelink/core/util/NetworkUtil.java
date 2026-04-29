package com.litelink.core.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

/**
 * 网络工具类
 * 封装常用网络操作，如获取IP地址、端口检测等
 */
public class NetworkUtil {

    private static final Logger logger = LogManager.getLogger(NetworkUtil.class);

    /**
     * 获取本机IP地址列表
     * 排除回环地址和虚拟网卡地址
     */
    public static List<String> getLocalIpAddresses() {
        List<String> ipList = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                // 排除回环接口和虚拟接口
                if (ni.isLoopback() || ni.isVirtual() || !ni.isUp()) {
                    continue;
                }
                // 排除一些常见的虚拟网卡名称
                String displayName = ni.getDisplayName().toLowerCase();
                if (displayName.contains("virtual") || displayName.contains("vmware") || 
                    displayName.contains("virtualbox") || displayName.contains("docker")) {
                    continue;
                }

                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    // 只获取IPv4地址，排除回环地址
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();
                        if (!ipList.contains(ip)) {
                            ipList.add(ip);
                        }
                    }
                }
            }
        } catch (SocketException e) {
            logger.error("获取本地IP地址失败: {}", e.getMessage());
        }
        // 如果没有获取到，尝试使用InetAddress获取
        if (ipList.isEmpty()) {
            try {
                InetAddress addr = InetAddress.getLocalHost();
                String ip = addr.getHostAddress();
                if (!"127.0.0.1".equals(ip) && !"localhost".equals(ip)) {
                    ipList.add(ip);
                }
            } catch (UnknownHostException e) {
                logger.error("获取本地主机地址失败: {}", e.getMessage());
            }
        }
        return ipList;
    }

    /**
     * 获取本机第一个可用的IP地址
     */
    public static String getLocalIpAddress() {
        List<String> ipList = getLocalIpAddresses();
        if (!ipList.isEmpty()) {
            return ipList.get(0);
        }
        return "127.0.0.1";
    }

    /**
     * 获取本机主机名
     */
    public static String getHostName() {
        try {
            InetAddress addr = InetAddress.getLocalHost();
            return addr.getHostName();
        } catch (UnknownHostException e) {
            logger.error("获取主机名失败: {}", e.getMessage());
            return "Unknown";
        }
    }

    /**
     * 检测端口是否可用
     */
    public static boolean isPortAvailable(int port) {
        if (port < 1 || port > 65535) {
            return false;
        }
        try (ServerSocket socket = new ServerSocket(port)) {
            socket.setReuseAddress(true);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 查找可用端口
     * 从startPort开始查找，最多查找maxAttempts个端口
     */
    public static int findAvailablePort(int startPort, int maxAttempts) {
        if (startPort < 1 || startPort > 65535) {
            startPort = 8000;
        }
        for (int i = 0; i < maxAttempts; i++) {
            int port = startPort + i;
            if (port > 65535) {
                break;
            }
            if (isPortAvailable(port)) {
                return port;
            }
        }
        // 如果没找到，尝试让系统分配一个随机端口
        try (ServerSocket socket = new ServerSocket(0)) {
            socket.setReuseAddress(true);
            return socket.getLocalPort();
        } catch (IOException e) {
            logger.error("查找可用端口失败: {}", e.getMessage());
            return -1;
        }
    }

    /**
     * 检测IP地址是否可达
     */
    public static boolean isReachable(String ip, int timeout) {
        if (StringUtil.isEmpty(ip)) {
            return false;
        }
        try {
            InetAddress addr = InetAddress.getByName(ip);
            return addr.isReachable(timeout);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * 检测IP地址是否可达（默认超时5秒）
     */
    public static boolean isReachable(String ip) {
        return isReachable(ip, 5000);
    }

    /**
     * 解析域名获取IP地址
     */
    public static List<String> resolveHostName(String hostName) {
        List<String> ipList = new ArrayList<>();
        if (StringUtil.isEmpty(hostName)) {
            return ipList;
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(hostName);
            for (InetAddress addr : addresses) {
                ipList.add(addr.getHostAddress());
            }
        } catch (UnknownHostException e) {
            logger.error("解析域名失败: {}", e.getMessage());
        }
        return ipList;
    }

    /**
     * 获取本地网络接口信息
     */
    public static List<NetworkInterfaceInfo> getNetworkInterfaces() {
        List<NetworkInterfaceInfo> interfaceList = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                NetworkInterfaceInfo info = new NetworkInterfaceInfo();
                info.setName(ni.getName());
                info.setDisplayName(ni.getDisplayName());
                info.setLoopback(ni.isLoopback());
                info.setVirtual(ni.isVirtual());
                info.setUp(ni.isUp());

                // 获取MAC地址
                byte[] mac = ni.getHardwareAddress();
                if (mac != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
                    }
                    info.setMacAddress(sb.toString());
                }

                // 获取IP地址
                List<String> ipList = new ArrayList<>();
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    ipList.add(addr.getHostAddress());
                }
                info.setIpAddresses(ipList);

                interfaceList.add(info);
            }
        } catch (SocketException e) {
            logger.error("获取网络接口信息失败: {}", e.getMessage());
        }
        return interfaceList;
    }

    /**
     * 获取广播地址
     */
    public static String getBroadcastAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) {
                    continue;
                }
                List<InterfaceAddress> interfaceAddresses = ni.getInterfaceAddresses();
                for (InterfaceAddress addr : interfaceAddresses) {
                    InetAddress broadcast = addr.getBroadcast();
                    if (broadcast != null && !broadcast.isLoopbackAddress()) {
                        return broadcast.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            logger.error("获取广播地址失败: {}", e.getMessage());
        }
        return "255.255.255.255";
    }

    /**
     * 网络接口信息类
     */
    public static class NetworkInterfaceInfo {
        private String name;
        private String displayName;
        private String macAddress;
        private List<String> ipAddresses;
        private boolean loopback;
        private boolean virtual;
        private boolean up;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }

        public String getMacAddress() {
            return macAddress;
        }

        public void setMacAddress(String macAddress) {
            this.macAddress = macAddress;
        }

        public List<String> getIpAddresses() {
            return ipAddresses;
        }

        public void setIpAddresses(List<String> ipAddresses) {
            this.ipAddresses = ipAddresses;
        }

        public boolean isLoopback() {
            return loopback;
        }

        public void setLoopback(boolean loopback) {
            this.loopback = loopback;
        }

        public boolean isVirtual() {
            return virtual;
        }

        public void setVirtual(boolean virtual) {
            this.virtual = virtual;
        }

        public boolean isUp() {
            return up;
        }

        public void setUp(boolean up) {
            this.up = up;
        }
    }
}
