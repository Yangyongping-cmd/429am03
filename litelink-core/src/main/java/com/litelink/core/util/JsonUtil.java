package com.litelink.core.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;

/**
 * JSON工具类
 * 基于Jackson封装常用JSON操作
 */
public class JsonUtil {

    private static final Logger logger = LogManager.getLogger(JsonUtil.class);

    // ObjectMapper是线程安全的，可以共享
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        // 忽略未知属性
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 允许空对象
        OBJECT_MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 日期格式化
        OBJECT_MAPPER.setDateFormat(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 将对象转换为JSON字符串
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.error("对象转JSON失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将对象转换为格式化的JSON字符串（带缩进）
     */
    public static String toJsonPretty(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.error("对象转格式化JSON失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将JSON字符串解析为指定类型的对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (StringUtil.isEmpty(json) || clazz == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            logger.error("JSON转对象失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将JSON字符串解析为Map
     */
    public static Map<String, Object> fromJsonToMap(String json) {
        if (StringUtil.isEmpty(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            logger.error("JSON转Map失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将JSON字符串解析为List
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> clazz) {
        if (StringUtil.isEmpty(json) || clazz == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<T>>() {});
        } catch (JsonProcessingException e) {
            logger.error("JSON转List失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将Map转换为JSON字符串
     */
    public static String mapToJson(Map<String, Object> map) {
        if (map == null) {
            return null;
        }
        return toJson(map);
    }

    /**
     * 将List转换为JSON字符串
     */
    public static String listToJson(List<?> list) {
        if (list == null) {
            return null;
        }
        return toJson(list);
    }

    /**
     * 判断字符串是否为有效的JSON
     */
    public static boolean isValidJson(String json) {
        if (StringUtil.isEmpty(json)) {
            return false;
        }
        try {
            OBJECT_MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * 获取JSON中的字符串值
     */
    public static String getString(String json, String key) {
        if (StringUtil.isEmpty(json) || StringUtil.isEmpty(key)) {
            return null;
        }
        try {
            Map<String, Object> map = fromJsonToMap(json);
            if (map != null && map.containsKey(key)) {
                Object value = map.get(key);
                return value != null ? value.toString() : null;
            }
        } catch (Exception e) {
            logger.error("获取JSON字符串值失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取JSON中的整数值
     */
    public static Integer getInteger(String json, String key) {
        if (StringUtil.isEmpty(json) || StringUtil.isEmpty(key)) {
            return null;
        }
        try {
            Map<String, Object> map = fromJsonToMap(json);
            if (map != null && map.containsKey(key)) {
                Object value = map.get(key);
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
            }
        } catch (Exception e) {
            logger.error("获取JSON整数值失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取JSON中的长整数值
     */
    public static Long getLong(String json, String key) {
        if (StringUtil.isEmpty(json) || StringUtil.isEmpty(key)) {
            return null;
        }
        try {
            Map<String, Object> map = fromJsonToMap(json);
            if (map != null && map.containsKey(key)) {
                Object value = map.get(key);
                if (value instanceof Number) {
                    return ((Number) value).longValue();
                }
            }
        } catch (Exception e) {
            logger.error("获取JSON长整数值失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取JSON中的布尔值
     */
    public static Boolean getBoolean(String json, String key) {
        if (StringUtil.isEmpty(json) || StringUtil.isEmpty(key)) {
            return null;
        }
        try {
            Map<String, Object> map = fromJsonToMap(json);
            if (map != null && map.containsKey(key)) {
                Object value = map.get(key);
                if (value instanceof Boolean) {
                    return (Boolean) value;
                }
            }
        } catch (Exception e) {
            logger.error("获取JSON布尔值失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 深拷贝对象（通过序列化/反序列化）
     */
    @SuppressWarnings("unchecked")
    public static <T> T deepCopy(T obj) {
        if (obj == null) {
            return null;
        }
        try {
            String json = toJson(obj);
            return (T) fromJson(json, obj.getClass());
        } catch (Exception e) {
            logger.error("深拷贝对象失败: {}", e.getMessage());
            return null;
        }
    }
}
