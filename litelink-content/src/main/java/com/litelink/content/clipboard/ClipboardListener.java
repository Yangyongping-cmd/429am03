package com.litelink.content.clipboard;

import java.awt.datatransfer.DataFlavor;

/**
 * 剪贴板监听器接口
 * 用于监听剪贴板内容变化
 */
public interface ClipboardListener {

    /**
     * 当剪贴板内容发生变化时调用
     * @param content 新的剪贴板内容（字符串形式）
     * @param flavor 数据类型
     */
    void onClipboardChanged(String content, DataFlavor flavor);

    /**
     * 当剪贴板文本内容变化时调用
     * @param text 新的文本内容
     */
    void onTextChanged(String text);

    /**
     * 当剪贴板图片内容变化时调用
     * @param imagePath 图片保存路径（临时文件）
     */
    void onImageChanged(String imagePath);

    /**
     * 当剪贴板文件列表变化时调用
     * @param filePaths 文件路径列表
     */
    void onFilesChanged(java.util.List<String> filePaths);
}
