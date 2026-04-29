package com.litelink.core.util;

import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串工具类
 * 封装常用字符串操作，基于Apache Commons Lang3增强
 */
public class StringUtil {

    // 手机号正则
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    // 邮箱正则
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    // IP地址正则
    private static final Pattern IP_PATTERN = Pattern.compile("^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");

    /**
     * 判断字符串是否为空
     */
    public static boolean isEmpty(String str) {
        return StringUtils.isEmpty(str);
    }

    /**
     * 判断字符串是否非空
     */
    public static boolean isNotEmpty(String str) {
        return StringUtils.isNotEmpty(str);
    }

    /**
     * 判断字符串是否为空白
     */
    public static boolean isBlank(String str) {
        return StringUtils.isBlank(str);
    }

    /**
     * 判断字符串是否非空白
     */
    public static boolean isNotBlank(String str) {
        return StringUtils.isNotBlank(str);
    }

    /**
     * 去除首尾空格
     */
    public static String trim(String str) {
        return StringUtils.trim(str);
    }

    /**
     * 去除所有空格
     */
    public static String trimAll(String str) {
        if (isEmpty(str)) {
            return str;
        }
        return str.replaceAll("\\s+", "");
    }

    /**
     * 截取字符串
     */
    public static String substring(String str, int start) {
        return StringUtils.substring(str, start);
    }

    /**
     * 截取字符串
     */
    public static String substring(String str, int start, int end) {
        return StringUtils.substring(str, start, end);
    }

    /**
     * 截取字符串，超出长度后加省略号
     */
    public static String truncate(String str, int maxLength) {
        if (isEmpty(str) || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "...";
    }

    /**
     * 生成UUID
     */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成带分隔符的UUID
     */
    public static String uuidWithSeparator() {
        return UUID.randomUUID().toString();
    }

    /**
     * MD5加密
     */
    public static String md5(String str) {
        if (isEmpty(str)) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * SHA-256加密
     */
    public static String sha256(String str) {
        if (isEmpty(str)) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(str.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256加密失败", e);
        }
    }

    /**
     * 验证手机号格式
     */
    public static boolean isPhone(String str) {
        if (isEmpty(str)) {
            return false;
        }
        Matcher matcher = PHONE_PATTERN.matcher(str);
        return matcher.matches();
    }

    /**
     * 验证邮箱格式
     */
    public static boolean isEmail(String str) {
        if (isEmpty(str)) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(str);
        return matcher.matches();
    }

    /**
     * 验证IP地址格式
     */
    public static boolean isIp(String str) {
        if (isEmpty(str)) {
            return false;
        }
        Matcher matcher = IP_PATTERN.matcher(str);
        return matcher.matches();
    }

    /**
     * 文本格式规整 - 去除多余空行
     */
    public static String removeExtraBlankLines(String text) {
        if (isEmpty(text)) {
            return text;
        }
        // 将多个连续换行替换为单个换行
        return text.replaceAll("(\\r?\\n)+", "\n").trim();
    }

    /**
     * 文本格式规整 - 去除首尾空白，保留中间空格
     */
    public static String normalizeText(String text) {
        if (isEmpty(text)) {
            return text;
        }
        // 去除首尾空白
        String result = text.trim();
        // 将多个连续空格替换为单个空格
        result = result.replaceAll(" +", " ");
        // 去除多余空行
        result = removeExtraBlankLines(result);
        return result;
    }

    /**
     * 文本格式规整 - 统一换行符为LF
     */
    public static String normalizeLineEndings(String text) {
        if (isEmpty(text)) {
            return text;
        }
        // 将CRLF和CR替换为LF
        return text.replaceAll("\\r\\n?", "\n");
    }

    /**
     * 文本格式规整 - 去除HTML标签
     */
    public static String removeHtmlTags(String text) {
        if (isEmpty(text)) {
            return text;
        }
        return text.replaceAll("<[^>]+>", "");
    }

    /**
     * 获取文件大小的可读表示
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    /**
     * 获取时间的可读表示
     */
    public static String formatTime(long milliseconds) {
        if (milliseconds < 1000) {
            return milliseconds + " ms";
        } else if (milliseconds < 60000) {
            return String.format("%.1f s", milliseconds / 1000.0);
        } else if (milliseconds < 3600000) {
            return String.format("%.1f min", milliseconds / 60000.0);
        } else {
            return String.format("%.1f h", milliseconds / 3600000.0);
        }
    }

    /**
     * 简单的字符串比较，忽略大小写
     */
    public static boolean equalsIgnoreCase(String str1, String str2) {
        return StringUtils.equalsIgnoreCase(str1, str2);
    }

    /**
     * 字符串连接
     */
    public static String join(Iterable<?> iterable, String separator) {
        return StringUtils.join(iterable, separator);
    }

    /**
     * 字符串分割
     */
    public static String[] split(String str, String separator) {
        return StringUtils.split(str, separator);
    }
}
