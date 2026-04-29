package com.litelink.persistence.entity;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

/**
 * 收藏实体类
 */
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private String contentType;
    private String category;
    private String tags;
    private Timestamp createTime;
    private Timestamp updateTime;
    private Integer useCount;

    public Favorite() {
    }

    public Favorite(String title, String content) {
        this.title = title;
        this.content = content;
        this.contentType = "TEXT";
        this.category = "default";
        this.useCount = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    /**
     * 设置标签列表（将List转为逗号分隔的字符串）
     */
    public void setTags(List<String> tagList) {
        if (tagList == null || tagList.isEmpty()) {
            this.tags = null;
        } else {
            this.tags = String.join(",", tagList);
        }
    }

    /**
     * 获取标签列表（将逗号分隔的字符串转为List）
     */
    public List<String> getTagList() {
        if (tags == null || tags.isEmpty()) {
            return Arrays.asList();
        }
        return Arrays.asList(tags.split(","));
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getUseCount() {
        return useCount;
    }

    public void setUseCount(Integer useCount) {
        this.useCount = useCount;
    }

    /**
     * 增加使用次数
     */
    public void incrementUseCount() {
        if (this.useCount == null) {
            this.useCount = 0;
        }
        this.useCount++;
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    /**
     * 获取内容预览（最多显示前100个字符）
     */
    public String getContentPreview() {
        if (content == null || content.isEmpty()) {
            return "";
        }
        // 替换换行和制表符为空格
        String preview = content.replaceAll("[\r\n\t]", " ");
        // 限制长度
        if (preview.length() > 100) {
            preview = preview.substring(0, 100) + "...";
        }
        return preview;
    }

    /**
     * 获取显示标题（如果标题为空则显示内容预览）
     */
    public String getDisplayTitle() {
        if (title != null && !title.isEmpty()) {
            return title;
        }
        return getContentPreview();
    }

    /**
     * 判断内容是否为图片
     */
    public boolean isImage() {
        return "IMAGE".equalsIgnoreCase(contentType);
    }

    /**
     * 判断内容是否为文本
     */
    public boolean isText() {
        return contentType == null || "TEXT".equalsIgnoreCase(contentType);
    }

    /**
     * 判断是否有标签
     */
    public boolean hasTags() {
        return tags != null && !tags.isEmpty();
    }

    /**
     * 判断是否包含指定标签
     */
    public boolean hasTag(String tag) {
        if (tag == null || tag.isEmpty()) {
            return false;
        }
        List<String> tagList = getTagList();
        return tagList.contains(tag.trim());
    }

    @Override
    public String toString() {
        return "Favorite{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", contentPreview='" + getContentPreview() + '\'' +
                ", contentType='" + contentType + '\'' +
                ", category='" + category + '\'' +
                ", tags='" + tags + '\'' +
                ", createTime=" + createTime +
                ", useCount=" + useCount +
                '}';
    }
}
