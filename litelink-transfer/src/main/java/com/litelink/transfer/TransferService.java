package com.litelink.transfer;

import com.litelink.core.config.AppConfig;
import com.litelink.core.constant.AppConstants;
import com.litelink.core.util.FileUtil;
import com.litelink.core.util.JsonUtil;
import com.litelink.core.util.StringUtil;
import com.litelink.transfer.discovery.DeviceInfo;
import com.litelink.transfer.discovery.DiscoveryService;
import com.litelink.transfer.protocol.TransferMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 传输服务类
 * 负责处理文本、文件、图片的网络传输
 */
public class TransferService {

    private static final Logger logger = LogManager.getLogger(TransferService.class);

    private final AppConfig config;
    private final DiscoveryService discoveryService;

    // 传输监听器列表
    private final List<TransferListener> listeners = new ArrayList<>();

    // 服务器Socket
    private ServerSocket serverSocket;

    // 服务器线程
    private Thread serverThread;
    private volatile boolean running = false;

    // 连接的客户端映射
    private final Map<String, Socket> connectedClients = new ConcurrentHashMap<>();

    // 传输会话映射
    private final Map<String, TransferSession> activeSessions = new ConcurrentHashMap<>();

    // 线程池
    private ExecutorService executorService;

    // 分块大小（128KB）
    private static final int CHUNK_SIZE = 128 * 1024;

    public TransferService(DiscoveryService discoveryService) {
        this.config = AppConfig.getInstance();
        this.discoveryService = discoveryService;
    }

    /**
     * 启动传输服务
     */
    public void start() {
        if (running) {
            logger.info("传输服务已在运行");
            return;
        }

        try {
            // 创建服务器Socket
            int port = config.getTransferPort();
            if (!com.litelink.core.util.NetworkUtil.isPortAvailable(port)) {
                port = com.litelink.core.util.NetworkUtil.findAvailablePort(port + 1, 100);
                logger.warn("端口 {} 已被占用，使用端口 {}", config.getTransferPort(), port);
                config.setTransferPort(port);
                config.saveConfig();
            }

            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);

            running = true;

            // 初始化线程池
            executorService = Executors.newCachedThreadPool();

            // 启动服务器监听线程
            serverThread = new Thread(this::listenForConnections, "Transfer-Server");
            serverThread.setDaemon(true);
            serverThread.start();

            logger.info("传输服务已启动，监听端口: {}", port);
        } catch (IOException e) {
            logger.error("启动传输服务失败: {}", e.getMessage());
            throw new RuntimeException("无法启动传输服务", e);
        }
    }

    /**
     * 停止传输服务
     */
    public void stop() {
        running = false;

        // 关闭所有活动的传输会话
        for (TransferSession session : activeSessions.values()) {
            session.cancel("服务停止");
        }
        activeSessions.clear();

        // 关闭所有客户端连接
        for (Socket socket : connectedClients.values()) {
            try {
                socket.close();
            } catch (IOException e) {
                // 忽略
            }
        }
        connectedClients.clear();

        // 关闭服务器Socket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                // 忽略
            }
        }

        // 关闭线程池
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
        }

        // 等待服务器线程结束
        if (serverThread != null && serverThread.isAlive()) {
            try {
                serverThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        logger.info("传输服务已停止");
    }

    /**
     * 监听连接请求
     */
    private void listenForConnections() {
        while (running) {
            try {
                Socket socket = serverSocket.accept();
                socket.setSoTimeout(AppConstants.CONNECTION_TIMEOUT);

                // 在新线程中处理连接
                executorService.execute(() -> handleIncomingConnection(socket));

            } catch (IOException e) {
                if (running) {
                    logger.error("接受连接失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 处理传入的连接
     */
    private void handleIncomingConnection(Socket socket) {
        try {
            String clientKey = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
            logger.info("收到连接请求: {}", clientKey);

            // 读取初始消息
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            // 读取握手消息
            TransferMessage handshake = (TransferMessage) ois.readObject();

            // 创建设备信息（简化版本）
            DeviceInfo deviceInfo = new DeviceInfo();
            deviceInfo.setDeviceId(handshake.getSenderId());
            deviceInfo.setDeviceName(handshake.getSenderName());
            deviceInfo.setDeviceIp(socket.getInetAddress().getHostAddress());

            // 通知监听器，决定是否接受连接
            boolean accept = notifyConnectionRequest(deviceInfo);

            if (accept) {
                // 接受连接
                connectedClients.put(clientKey, socket);
                notifyConnected(deviceInfo);
                logger.info("已接受连接: {}", clientKey);

                // 开始处理消息
                handleMessageLoop(socket, ois, oos, deviceInfo);
            } else {
                // 拒绝连接
                TransferMessage response = new TransferMessage();
                response.setStatusCode(403);
                response.setStatusMessage("连接被拒绝");
                oos.writeObject(response);
                oos.flush();

                socket.close();
                logger.info("已拒绝连接: {}", clientKey);
            }

        } catch (Exception e) {
            logger.error("处理连接失败: {}", e.getMessage());
            try {
                socket.close();
            } catch (IOException ex) {
                // 忽略
            }
        }
    }

    /**
     * 处理消息循环
     */
    private void handleMessageLoop(Socket socket, ObjectInputStream ois, ObjectOutputStream oos, DeviceInfo deviceInfo) {
        while (running && !socket.isClosed()) {
            try {
                Object obj = ois.readObject();
                if (obj instanceof TransferMessage) {
                    TransferMessage message = (TransferMessage) obj;
                    handleMessage(message, oos, deviceInfo);
                }
            } catch (EOFException e) {
                // 连接正常关闭
                break;
            } catch (SocketException e) {
                // Socket关闭
                break;
            } catch (Exception e) {
                logger.error("处理消息失败: {}", e.getMessage());
                break;
            }
        }

        // 连接关闭
        String clientKey = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        connectedClients.remove(clientKey);
        notifyDisconnected(deviceInfo, "连接关闭");

        try {
            socket.close();
        } catch (IOException e) {
            // 忽略
        }
    }

    /**
     * 处理收到的消息
     */
    private void handleMessage(TransferMessage message, ObjectOutputStream oos, DeviceInfo deviceInfo) throws IOException {
        logger.debug("收到消息: {}", message);

        if (message.isTextMessage()) {
            // 处理文本消息
            handleTextMessage(message, deviceInfo);
        } else if (message.isFileRequest() || message.isImageMessage()) {
            // 处理文件/图片传输请求
            handleFileRequest(message, oos, deviceInfo);
        } else if (message.isFileData()) {
            // 处理文件数据块
            handleFileData(message, deviceInfo);
        } else if (message.isTransferComplete()) {
            // 处理传输完成
            handleTransferComplete(message, deviceInfo);
        } else if (message.isDisconnect()) {
            // 处理断开连接
            notifyDisconnected(deviceInfo, "对方主动断开");
        } else if (message.isHeartbeat()) {
            // 心跳消息，忽略或响应
            sendHeartbeatResponse(oos);
        }
    }

    /**
     * 处理文本消息
     */
    private void handleTextMessage(TransferMessage message, DeviceInfo deviceInfo) {
        String content = message.getContent();
        if (content != null) {
            logger.info("收到来自 {} 的文本消息: {}", deviceInfo.getDisplayName(),
                    content.length() > 100 ? content.substring(0, 100) + "..." : content);
            notifyTextReceived(deviceInfo, content);
        }
    }

    /**
     * 处理文件传输请求
     */
    private void handleFileRequest(TransferMessage message, ObjectOutputStream oos, DeviceInfo deviceInfo) throws IOException {
        String fileName = message.getFileName();
        long fileSize = message.getFileSize();
        String fileType = message.getFileType();

        logger.info("收到来自 {} 的文件传输请求: {} ({} 字节)", 
                deviceInfo.getDisplayName(), fileName, fileSize);

        // 通知监听器，决定是否接受
        boolean accept = notifyFileTransferRequest(deviceInfo, fileName, fileSize, fileType);

        // 计算块数
        int totalChunks = (int) Math.ceil((double) fileSize / CHUNK_SIZE);

        // 发送响应
        TransferMessage response = TransferMessage.createFileResponse(
                discoveryService.getDeviceId(),
                accept,
                totalChunks
        );
        oos.writeObject(response);
        oos.flush();

        if (accept) {
            // 开始接收文件
            String transferId = StringUtil.uuid();
            String savePath = generateSavePath(fileName);

            TransferSession session = new TransferSession(
                    transferId,
                    deviceInfo,
                    fileName,
                    fileSize,
                    TransferSession.DIRECTION_RECEIVE,
                    savePath,
                    totalChunks
            );
            activeSessions.put(transferId, session);

            notifyTransferStart(transferId, deviceInfo, fileName, fileSize, TransferSession.DIRECTION_RECEIVE);
        }
    }

    /**
     * 处理文件数据块
     */
    private void handleFileData(TransferMessage message, DeviceInfo deviceInfo) {
        // 找到对应的会话（简化处理，实际需要更复杂的会话管理）
        // 这里为了简化，假设每次只有一个传输
        for (TransferSession session : activeSessions.values()) {
            if (TransferSession.DIRECTION_RECEIVE.equals(session.getDirection())) {
                // 实际实现中需要接收字节数据
                // 这里只是框架
                break;
            }
        }
    }

    /**
     * 处理传输完成
     */
    private void handleTransferComplete(TransferMessage message, DeviceInfo deviceInfo) {
        boolean success = message.isAccepted();
        String msg = message.getStatusMessage();

        // 找到对应的会话
        for (TransferSession session : activeSessions.values()) {
            if (TransferSession.DIRECTION_RECEIVE.equals(session.getDirection())) {
                notifyTransferComplete(session.getTransferId(), deviceInfo, 
                        new File(session.getSavePath()), success, msg);
                activeSessions.remove(session.getTransferId());
                break;
            }
        }
    }

    /**
     * 发送心跳响应
     */
    private void sendHeartbeatResponse(ObjectOutputStream oos) throws IOException {
        TransferMessage response = TransferMessage.createHeartbeat(discoveryService.getDeviceId());
        oos.writeObject(response);
        oos.flush();
    }

    /**
     * 连接到指定设备
     */
    public boolean connectToDevice(DeviceInfo deviceInfo) {
        if (deviceInfo == null) {
            return false;
        }

        try {
            Socket socket = new Socket();
            socket.setSoTimeout(AppConstants.CONNECTION_TIMEOUT);
            socket.connect(new InetSocketAddress(deviceInfo.getDeviceIp(), deviceInfo.getTransferPort()), 
                    AppConstants.CONNECTION_TIMEOUT);

            // 发送握手消息
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            TransferMessage handshake = new TransferMessage();
            handshake.setSenderId(discoveryService.getDeviceId());
            handshake.setSenderName(discoveryService.getDeviceName());
            oos.writeObject(handshake);
            oos.flush();

            // 读取响应
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            TransferMessage response = (TransferMessage) ois.readObject();

            if (response.isAccepted()) {
                String clientKey = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
                connectedClients.put(clientKey, socket);
                notifyConnected(deviceInfo);

                // 启动消息处理线程
                executorService.execute(() -> handleMessageLoop(socket, ois, oos, deviceInfo));

                logger.info("已连接到设备: {}", deviceInfo.getDisplayName());
                return true;
            } else {
                socket.close();
                logger.info("连接被拒绝: {}", response.getStatusMessage());
                return false;
            }

        } catch (Exception e) {
            logger.error("连接到设备失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 发送文本消息
     */
    public boolean sendText(DeviceInfo deviceInfo, String content) {
        if (deviceInfo == null || content == null) {
            return false;
        }

        // 找到对应的连接
        Socket socket = findSocketForDevice(deviceInfo);
        if (socket == null) {
            // 尝试连接
            if (!connectToDevice(deviceInfo)) {
                logger.error("无法连接到设备: {}", deviceInfo.getDisplayName());
                return false;
            }
            socket = findSocketForDevice(deviceInfo);
        }

        if (socket == null) {
            return false;
        }

        try {
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            TransferMessage message = TransferMessage.createTextMessage(
                    discoveryService.getDeviceId(),
                    discoveryService.getDeviceName(),
                    content
            );
            oos.writeObject(message);
            oos.flush();

            logger.info("已发送文本到: {}", deviceInfo.getDisplayName());
            return true;
        } catch (IOException e) {
            logger.error("发送文本失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 发送文件
     */
    public String sendFile(DeviceInfo deviceInfo, File file, String fileType) {
        if (deviceInfo == null || file == null || !file.exists()) {
            return null;
        }

        String transferId = StringUtil.uuid();
        String fileName = file.getName();
        long fileSize = file.length();

        // 通知传输开始
        notifyTransferStart(transferId, deviceInfo, fileName, fileSize, TransferSession.DIRECTION_SEND);

        // 实际发送逻辑（简化版）
        // 这里只是框架，实际实现需要处理分块传输

        return transferId;
    }

    /**
     * 取消传输
     */
    public void cancelTransfer(String transferId, String reason) {
        TransferSession session = activeSessions.get(transferId);
        if (session != null) {
            session.cancel(reason);
            activeSessions.remove(transferId);
            notifyTransferCancelled(transferId, reason);
        }
    }

    /**
     * 找到设备对应的Socket
     */
    private Socket findSocketForDevice(DeviceInfo deviceInfo) {
        String targetIp = deviceInfo.getDeviceIp();
        for (Map.Entry<String, Socket> entry : connectedClients.entrySet()) {
            if (entry.getKey().startsWith(targetIp + ":")) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * 生成保存路径
     */
    private String generateSavePath(String fileName) {
        String transferDir = FileUtil.getTransferDirectory();
        String baseName = FileUtil.getBaseName(fileName);
        String extension = FileUtil.getExtension(fileName);
        String newName = baseName + "_" + System.currentTimeMillis();
        if (!extension.isEmpty()) {
            newName += "." + extension;
        }
        return transferDir + AppConstants.FILE_SEPARATOR + newName;
    }

    // 通知方法

    private boolean notifyConnectionRequest(DeviceInfo deviceInfo) {
        boolean accept = true;
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                if (!listener.onConnectionRequest(deviceInfo)) {
                    accept = false;
                }
            }
        }
        return accept;
    }

    private void notifyConnected(DeviceInfo deviceInfo) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onConnected(deviceInfo);
            }
        }
    }

    private void notifyDisconnected(DeviceInfo deviceInfo, String reason) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onDisconnected(deviceInfo, reason);
            }
        }
    }

    private boolean notifyFileTransferRequest(DeviceInfo deviceInfo, String fileName, long fileSize, String fileType) {
        boolean accept = true;
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                if (!listener.onFileTransferRequest(deviceInfo, fileName, fileSize, fileType)) {
                    accept = false;
                }
            }
        }
        return accept;
    }

    private void notifyTextReceived(DeviceInfo deviceInfo, String content) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onTextReceived(deviceInfo, content);
            }
        }
    }

    private void notifyTransferStart(String transferId, DeviceInfo deviceInfo, String fileName, long totalSize, String direction) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onTransferStart(transferId, deviceInfo, fileName, totalSize, direction);
            }
        }
    }

    private void notifyTransferProgress(String transferId, int progress, long bytesTransferred, long bytesTotal) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onTransferProgress(transferId, progress, bytesTransferred, bytesTotal);
            }
        }
    }

    private void notifyTransferComplete(String transferId, DeviceInfo deviceInfo, File file, boolean success, String message) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onTransferComplete(transferId, deviceInfo, file, success, message);
            }
        }
    }

    private void notifyTransferCancelled(String transferId, String reason) {
        synchronized (listeners) {
            for (TransferListener listener : listeners) {
                listener.onTransferCancelled(transferId, reason);
            }
        }
    }

    // 添加/移除监听器

    public void addTransferListener(TransferListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.add(listener);
            }
        }
    }

    public void removeTransferListener(TransferListener listener) {
        if (listener != null) {
            synchronized (listeners) {
                listeners.remove(listener);
            }
        }
    }

    // Getter 方法

    public boolean isRunning() {
        return running;
    }

    public List<TransferListener> getListeners() {
        return new ArrayList<>(listeners);
    }
}
