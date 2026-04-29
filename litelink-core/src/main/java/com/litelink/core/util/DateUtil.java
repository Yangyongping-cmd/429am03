package com.litelink.core.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * 日期工具类
 * 封装常用日期操作，支持Java 8新时间API
 */
public class DateUtil {

    // 常用日期格式
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    public static final String HH_MM_SS = "HH:mm:ss";
    public static final String YYYY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";

    // DateTimeFormatter (线程安全)
    public static final DateTimeFormatter FORMATTER_YYYY_MM_DD = DateTimeFormatter.ofPattern(YYYY_MM_DD);
    public static final DateTimeFormatter FORMATTER_YYYY_MM_DD_HH_MM_SS = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);
    public static final DateTimeFormatter FORMATTER_HH_MM_SS = DateTimeFormatter.ofPattern(HH_MM_SS);

    /**
     * 获取当前日期字符串 (yyyy-MM-dd)
     */
    public static String getCurrentDate() {
        return formatDate(LocalDate.now(), YYYY_MM_DD);
    }

    /**
     * 获取当前时间字符串 (yyyy-MM-dd HH:mm:ss)
     */
    public static String getCurrentTime() {
        return formatDate(LocalDateTime.now(), YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 获取当前时间戳
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Date转LocalDateTime
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    /**
     * LocalDateTime转Date
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 格式化日期 (SimpleDateFormat，非线程安全)
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null || StringUtil.isEmpty(pattern)) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        return sdf.format(date);
    }

    /**
     * 格式化日期 (Java 8 API，线程安全)
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null || StringUtil.isEmpty(pattern)) {
            return null;
        }
        return DateTimeFormatter.ofPattern(pattern).format(date);
    }

    /**
     * 格式化日期时间 (Java 8 API，线程安全)
     */
    public static String formatDate(LocalDateTime dateTime, String pattern) {
        if (dateTime == null || StringUtil.isEmpty(pattern)) {
            return null;
        }
        return DateTimeFormatter.ofPattern(pattern).format(dateTime);
    }

    /**
     * 解析日期字符串
     */
    public static Date parseDate(String dateStr, String pattern) {
        if (StringUtil.isEmpty(dateStr) || StringUtil.isEmpty(pattern)) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 解析日期字符串为LocalDate
     */
    public static LocalDate parseLocalDate(String dateStr, String pattern) {
        if (StringUtil.isEmpty(dateStr) || StringUtil.isEmpty(pattern)) {
            return null;
        }
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析日期字符串为LocalDateTime
     */
    public static LocalDateTime parseLocalDateTime(String dateStr, String pattern) {
        if (StringUtil.isEmpty(dateStr) || StringUtil.isEmpty(pattern)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取日期是星期几 (1-7，1是星期一)
     */
    public static int getDayOfWeek(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int day = cal.get(Calendar.DAY_OF_WEEK);
        return day == 1 ? 7 : day - 1;
    }

    /**
     * 获取日期是星期几 (中文)
     */
    public static String getDayOfWeekChinese(Date date) {
        int day = getDayOfWeek(date);
        String[] weeks = {"", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        return weeks[day];
    }

    /**
     * 获取日期是当月的第几天
     */
    public static int getDayOfMonth(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * 获取日期是当年的第几天
     */
    public static int getDayOfYear(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.DAY_OF_YEAR);
    }

    /**
     * 获取月份
     */
    public static int getMonth(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.MONTH) + 1;
    }

    /**
     * 获取年份
     */
    public static int getYear(Date date) {
        if (date == null) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return cal.get(Calendar.YEAR);
    }

    /**
     * 计算两个日期之间的天数差
     */
    public static long daysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        long start = startDate.getTime();
        long end = endDate.getTime();
        return (end - start) / (1000 * 60 * 60 * 24);
    }

    /**
     * 计算两个日期之间的天数差 (Java 8 API)
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * 日期加减天数
     */
    public static Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_YEAR, days);
        return cal.getTime();
    }

    /**
     * 日期加减月数
     */
    public static Date addMonths(Date date, int months) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, months);
        return cal.getTime();
    }

    /**
     * 日期加减年数
     */
    public static Date addYears(Date date, int years) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.YEAR, years);
        return cal.getTime();
    }

    /**
     * 获取当天开始时间
     */
    public static Date getStartOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * 获取当天结束时间
     */
    public static Date getEndOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * 判断是否为今天
     */
    public static boolean isToday(Date date) {
        if (date == null) {
            return false;
        }
        String dateStr = formatDate(date, YYYY_MM_DD);
        String todayStr = getCurrentDate();
        return dateStr.equals(todayStr);
    }

    /**
     * 判断是否为昨天
     */
    public static boolean isYesterday(Date date) {
        if (date == null) {
            return false;
        }
        Date yesterday = addDays(new Date(), -1);
        String dateStr = formatDate(date, YYYY_MM_DD);
        String yesterdayStr = formatDate(yesterday, YYYY_MM_DD);
        return dateStr.equals(yesterdayStr);
    }

    /**
     * 格式化相对时间 (如：刚刚、5分钟前、1小时前、昨天 12:30)
     */
    public static String formatRelativeTime(Date date) {
        if (date == null) {
            return "";
        }
        long now = System.currentTimeMillis();
        long time = date.getTime();
        long diff = now - time;

        if (diff < 0) {
            return formatDate(date, YYYY_MM_DD_HH_MM);
        }

        // 小于1分钟
        if (diff < 60 * 1000) {
            return "刚刚";
        }

        // 小于1小时
        if (diff < 60 * 60 * 1000) {
            return (diff / (60 * 1000)) + "分钟前";
        }

        // 小于24小时
        if (diff < 24 * 60 * 60 * 1000) {
            return (diff / (60 * 60 * 1000)) + "小时前";
        }

        // 昨天
        if (isYesterday(date)) {
            return "昨天 " + formatDate(date, HH_MM_SS);
        }

        // 一周内
        if (diff < 7 * 24 * 60 * 60 * 1000) {
            return getDayOfWeekChinese(date) + " " + formatDate(date, HH_MM_SS);
        }

        // 超过一周
        return formatDate(date, YYYY_MM_DD);
    }

    /**
     * 格式化耗时 (如：3分25秒、1小时30分)
     */
    public static String formatDuration(long milliseconds) {
        if (milliseconds < 0) {
            return "0秒";
        }

        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%d天%d小时", days, hours % 24);
        } else if (hours > 0) {
            return String.format("%d小时%d分钟", hours, minutes % 60);
        } else if (minutes > 0) {
            return String.format("%d分钟%d秒", minutes, seconds % 60);
        } else {
            return String.format("%d秒", seconds);
        }
    }
}
