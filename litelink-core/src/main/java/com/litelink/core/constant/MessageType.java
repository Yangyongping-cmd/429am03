package com.litelink.core.constant;

/**
 * 消息类型枚举
 */
public enum MessageType {

    /**
     * 发现请求
     */
    DISCOVERY_REQUEST(1, "发现请求"),

    /**
     * 发现响应
     */
    DISCOVERY_RESPONSE(2, "发现响应"),

    /**
     * 文本消息
     */
    TEXT(10, "文本消息"),

    /**
     * 文件传输请求
     */
    FILE_REQUEST(20, "文件传输请求"),

    /**
     * 文件传输响应
     */
    FILE_RESPONSE(21, "文件传输响应"),

    /**
     * 文件数据
     */
    FILE_DATA(22, "文件数据"),

    /**
     * 文件传输完成
     */
    FILE_COMPLETE(23, "文件传输完成"),

    /**
     * 图片传输
     */
    IMAGE(30, "图片传输"),

    /**
     * 心跳检测
     */
    HEARTBEAT(90, "心跳检测"),

    /**
     * 断开连接
     */
    DISCONNECT(99, "断开连接");

    private final int code;
    private final String description;

    MessageType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据代码获取消息类型
     */
    public static MessageType fromCode(int code) {
        for (MessageType type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
