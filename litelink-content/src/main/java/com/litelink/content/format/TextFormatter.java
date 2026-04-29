package com.litelink.content.format;

import com.litelink.core.util.StringUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文本格式规整器
 * 提供文本格式化、清理、转换等功能
 */
public class TextFormatter {

    private static final Logger logger = LogManager.getLogger(TextFormatter.class);

    // HTML标签正则
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");
    // 多余空白正则
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile(" +");
    private static final Pattern MULTIPLE_LINES_PATTERN = Pattern.compile("(\\r?\\n){3,}");
    // 多余制表符正则
    private static final Pattern MULTIPLE_TABS_PATTERN = Pattern.compile("\t+");
    // URL正则
    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+",
            Pattern.CASE_INSENSITIVE
    );
    // 邮箱正则
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}",
            Pattern.CASE_INSENSITIVE
    );
    // 手机号正则
    private static final Pattern PHONE_PATTERN = Pattern.compile("1[3-9]\\d{9}");
    // 身份证号正则
    private static final Pattern ID_CARD_PATTERN = Pattern.compile(
            "[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]"
    );

    /**
     * 文本格式枚举
     */
    public enum FormatType {
        /**
         * 去除多余空白
         */
        REMOVE_EXTRA_SPACE,
        /**
         * 去除HTML标签
         */
        REMOVE_HTML,
        /**
         * 统一换行符
         */
        NORMALIZE_LINE,
        /**
         * 去除空行
         */
        REMOVE_BLANK_LINES,
        /**
         * 全角转半角
         */
        FULL_TO_HALF,
        /**
         * 半角转全角
         */
        HALF_TO_FULL,
        /**
         * 去除特殊字符
         */
        REMOVE_SPECIAL_CHARS,
        /**
         * 首字母大写
         */
        CAPITALIZE,
        /**
         * 全部大写
         */
        TO_UPPER,
        /**
         * 全部小写
         */
        TO_LOWER,
        /**
         * 去除首尾空白
         */
        TRIM,
        /**
         * 去除所有空白
         */
        REMOVE_ALL_SPACE,
        /**
         * 统一制表符为空格
         */
        TAB_TO_SPACE
    }

    /**
     * 应用单一格式
     */
    public static String applyFormat(String text, FormatType formatType) {
        if (StringUtil.isBlank(text)) {
            return text;
        }

        String result = text;
        switch (formatType) {
            case REMOVE_EXTRA_SPACE:
                result = removeExtraSpaces(result);
                break;
            case REMOVE_HTML:
                result = removeHtmlTags(result);
                break;
            case NORMALIZE_LINE:
                result = normalizeLineEndings(result);
                break;
            case REMOVE_BLANK_LINES:
                result = removeBlankLines(result);
                break;
            case FULL_TO_HALF:
                result = fullToHalfWidth(result);
                break;
            case HALF_TO_FULL:
                result = halfToFullWidth(result);
                break;
            case REMOVE_SPECIAL_CHARS:
                result = removeSpecialChars(result);
                break;
            case CAPITALIZE:
                result = capitalize(result);
                break;
            case TO_UPPER:
                result = result.toUpperCase();
                break;
            case TO_LOWER:
                result = result.toLowerCase();
                break;
            case TRIM:
                result = result.trim();
                break;
            case REMOVE_ALL_SPACE:
                result = result.replaceAll("\\s", "");
                break;
            case TAB_TO_SPACE:
                result = result.replace("\t", "    ");
                break;
        }
        return result;
    }

    /**
     * 应用多个格式
     */
    public static String applyFormats(String text, FormatType... formats) {
        if (StringUtil.isBlank(text) || formats == null || formats.length == 0) {
            return text;
        }

        String result = text;
        for (FormatType format : formats) {
            result = applyFormat(result, format);
        }
        return result;
    }

    /**
     * 去除多余空白
     */
    public static String removeExtraSpaces(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 替换多个空格为单个空格
        text = MULTIPLE_SPACES_PATTERN.matcher(text).replaceAll(" ");
        // 替换多个制表符为单个制表符
        text = MULTIPLE_TABS_PATTERN.matcher(text).replaceAll("\t");
        // 替换多个空行为两个换行
        text = MULTIPLE_LINES_PATTERN.matcher(text).replaceAll("\n\n");
        return text;
    }

    /**
     * 去除HTML标签
     */
    public static String removeHtmlTags(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 先替换换行标签为换行符
        text = text.replaceAll("<br\\s*/?>", "\n");
        text = text.replaceAll("<p\\s*/?>", "\n\n");
        // 去除其他HTML标签
        text = HTML_TAG_PATTERN.matcher(text).replaceAll("");
        // 解码HTML实体
        text = decodeHtmlEntities(text);
        return text;
    }

    /**
     * 解码HTML实体
     */
    private static String decodeHtmlEntities(String text) {
        text = text.replace("&nbsp;", " ");
        text = text.replace("&amp;", "&");
        text = text.replace("&lt;", "<");
        text = text.replace("&gt;", ">");
        text = text.replace("&quot;", "\"");
        text = text.replace("&#39;", "'");
        text = text.replace("&mdash;", "—");
        text = text.replace("&hellip;", "…");
        return text;
    }

    /**
     * 统一换行符为LF
     */
    public static String normalizeLineEndings(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 将CRLF和CR替换为LF
        text = text.replace("\r\n", "\n");
        text = text.replace("\r", "\n");
        return text;
    }

    /**
     * 去除空行
     */
    public static String removeBlankLines(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 统一换行符
        text = normalizeLineEndings(text);
        // 去除只包含空白的行
        text = text.replaceAll("(?m)^[ \\t]*$", "");
        // 去除多余空行
        text = text.replaceAll("\n{3,}", "\n\n");
        // 去除首尾空行
        text = text.replaceAll("^\\n+", "");
        text = text.replaceAll("\\n+$", "");
        return text;
    }

    /**
     * 全角转半角
     */
    public static String fullToHalfWidth(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 65281 && c <= 65374) {
                // 全角字符转半角
                sb.append((char) (c - 65248));
            } else if (c == 12288) {
                // 全角空格转半角空格
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 半角转全角
     */
    public static String halfToFullWidth(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 33 && c <= 126) {
                // 半角字符转全角
                sb.append((char) (c + 65248));
            } else if (c == ' ') {
                // 半角空格转全角空格
                sb.append((char) 12288);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 去除特殊字符（只保留中文、英文、数字、常用标点）
     */
    public static String removeSpecialChars(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 保留：中文、英文、数字、常用标点、空格、换行、制表符
        return text.replaceAll("[^\\u4e00-\\u9fa5\\w\\s!@#$%^&*()_+\\-=\\[\\]{};':\",.<>?/\\\\|`~！￥……（）——【】；''：\"\"，。《》？、`~\\n\\t]", "");
    }

    /**
     * 首字母大写
     */
    public static String capitalize(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        text = text.trim();
        if (text.isEmpty()) {
            return text;
        }
        // 首字母大写，其余保持原样
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /**
     * 每个句子首字母大写
     */
    public static String capitalizeEachSentence(String text) {
        if (StringUtil.isBlank(text)) {
            return text;
        }
        // 按句子结束符分割
        Pattern pattern = Pattern.compile("([.!?。！？]+)");
        String[] parts = pattern.split(text);
        Matcher matcher = pattern.matcher(text);
        List<String> separators = new ArrayList<>();
        while (matcher.find()) {
            separators.add(matcher.group());
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (!part.isEmpty()) {
                result.append(capitalize(part));
            }
            if (i < separators.size()) {
                result.append(separators.get(i)).append(" ");
            }
        }
        return result.toString().trim();
    }

    /**
     * 提取URL
     */
    public static List<String> extractUrls(String text) {
        List<String> urls = new ArrayList<>();
        if (StringUtil.isBlank(text)) {
            return urls;
        }
        Matcher matcher = URL_PATTERN.matcher(text);
        while (matcher.find()) {
            String url = matcher.group();
            if (!urls.contains(url)) {
                urls.add(url);
            }
        }
        return urls;
    }

    /**
     * 提取邮箱
     */
    public static List<String> extractEmails(String text) {
        List<String> emails = new ArrayList<>();
        if (StringUtil.isBlank(text)) {
            return emails;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        while (matcher.find()) {
            String email = matcher.group();
            if (!emails.contains(email)) {
                emails.add(email);
            }
        }
        return emails;
    }

    /**
     * 提取手机号
     */
    public static List<String> extractPhones(String text) {
        List<String> phones = new ArrayList<>();
        if (StringUtil.isBlank(text)) {
            return phones;
        }
        Matcher matcher = PHONE_PATTERN.matcher(text);
        while (matcher.find()) {
            String phone = matcher.group();
            if (!phones.contains(phone)) {
                phones.add(phone);
            }
        }
        return phones;
    }

    /**
     * 提取身份证号
     */
    public static List<String> extractIdCards(String text) {
        List<String> idCards = new ArrayList<>();
        if (StringUtil.isBlank(text)) {
            return idCards;
        }
        Matcher matcher = ID_CARD_PATTERN.matcher(text);
        while (matcher.find()) {
            String idCard = matcher.group();
            if (!idCards.contains(idCard)) {
                idCards.add(idCard);
            }
        }
        return idCards;
    }

    /**
     * 统计字符数
     */
    public static int countChars(String text) {
        if (text == null) {
            return 0;
        }
        return text.length();
    }

    /**
     * 统计字数（中文算1字，英文单词算1字，数字算1字）
     */
    public static int countWords(String text) {
        if (StringUtil.isBlank(text)) {
            return 0;
        }
        int count = 0;
        // 中文和全角字符
        Pattern chinesePattern = Pattern.compile("[\\u4e00-\\u9fa5\\uff00-\\uffef]");
        Matcher chineseMatcher = chinesePattern.matcher(text);
        while (chineseMatcher.find()) {
            count++;
        }
        // 英文单词
        Pattern wordPattern = Pattern.compile("[a-zA-Z]+");
        Matcher wordMatcher = wordPattern.matcher(text);
        while (wordMatcher.find()) {
            count++;
        }
        // 数字
        Pattern numPattern = Pattern.compile("\\d+");
        Matcher numMatcher = numPattern.matcher(text);
        while (numMatcher.find()) {
            count++;
        }
        return count;
    }

    /**
     * 统计行数
     */
    public static int countLines(String text) {
        if (text == null) {
            return 0;
        }
        if (text.isEmpty()) {
            return 1;
        }
        int lines = 1;
        for (char c : text.toCharArray()) {
            if (c == '\n') {
                lines++;
            }
        }
        return lines;
    }

    /**
     * 统计段落数
     */
    public static int countParagraphs(String text) {
        if (StringUtil.isBlank(text)) {
            return 0;
        }
        // 统一换行符
        text = normalizeLineEndings(text);
        // 按空行分割
        String[] paragraphs = text.split("\n\n+");
        int count = 0;
        for (String p : paragraphs) {
            if (StringUtil.isNotBlank(p.trim())) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获取格式化预览
     */
    public static String getFormatPreview(String text, int maxLength) {
        if (StringUtil.isBlank(text)) {
            return "";
        }
        String preview = text.replaceAll("\\s+", " ");
        if (preview.length() > maxLength) {
            preview = preview.substring(0, maxLength) + "...";
        }
        return preview;
    }
}
