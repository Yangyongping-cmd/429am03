package com.litelink.persistence.entity;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 剪贴板历史实体类
 */
public class ClipboardHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String content;
    private String contentType;
    private String source;
    private Timestamp createTime;
    private Timestamp lastUseTime;
    private Integer useCount;
    private Boolean isFavorite;

    public ClipboardHistory() {
    }

    public ClipboardHistory(String content) {
        this.content = content;
        this.contentType = "TEXT";
        this.useCount = 0;
        this.isFavorite = false;
    }

    public ClipboardHistory(String content, String contentType) {
        this.content = content;
        this.contentType = contentType;
        this.useCount = 0;
        this.isFavorite = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getLastUseTime() {
        return lastUseTime;
    }

    public void setLastUseTime(Timestamp lastUseTime) {
        this.lastUseTime = lastUseTime;
    }

    public Integer getUseCount() {
        return useCount;
    }

    public void setUseCount(Integer useCount) {
        this.useCount = useCount;
    }

    public Boolean getIsFavorite() {
        return isFavorite;
    }

    public void setIsFavorite(Boolean isFavorite) {
        this.isFavorite = isFavorite;
    }

    /**
     * 增加使用次数
     */
    public void incrementUseCount() {
        if (this.useCount == null) {
            this.useCount = 0;
        }
        this.useCount++;
        this.lastUseTime = new Timestamp(System.currentTimeMillis());
    }

    /**
     * 获取内容预览（最多显示前50个字符）
     */
    public String getContentPreview() {
        if (content == null || content.isEmpty()) {
            return "";
        }
        // 替换换行和制表符为空格
        String preview = content.replaceAll("[\r\n\t]", " ");
        // 限制长度
        if (preview.length() > 50) {
            preview = preview.substring(0, 50) + "...";
        }
        return preview;
    }

    /**
     * 判断内容是否为图片
     */
    public boolean isImage() {
        return "IMAGE".equalsIgnoreCase(contentType);
    }

    /**
     * 判断内容是否为文件
     */
    public boolean isFile() {
        return "FILE".equalsIgnoreCase(contentType);
    }

    /**
     * 判断内容是否为文本
     */
    public boolean isText() {
        return contentType == null || "TEXT".equalsIgnoreCase(contentType);
    }

    @Override
    public String toString() {
        return "ClipboardHistory{" +
                "id=" + id +
                ", contentPreview='" + getContentPreview() + '\'' +
                ", contentType='" + contentType + '\'' +
                ", createTime=" + createTime +
                ", useCount=" + useCount +
                ", isFavorite=" + isFavorite +
                '}';
    }
}
