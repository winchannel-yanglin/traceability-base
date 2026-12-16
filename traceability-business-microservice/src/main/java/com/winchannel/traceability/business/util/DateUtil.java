package com.winchannel.traceability.business.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    /**
     * zero - 0
     */
    public static final int ZERO = 0;

    /**
     * max hour
     */
    public static final int MAX_HOUR = 23;

    /**
     * max minute
     */
    public static final int MAX_MINUTE = 59;

    /**
     * max second
     */
    public static final int MAX_SECOND = 59;

    /**
     * max millisecond
     */
    public static final int MAX_MILLISECOND = 999;

    /**
     * days of one week
     */
    public static final int DAYS_OF_WEEK = 7;

    /**
     * default datetime pattern
     */
    public static final String DEFAULT_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /*
     *  获取格式化时间
     */
    public static String getDate(){
        String res;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
        res = simpleDateFormat.format(date);
        return res;
    }

    public static Long getLongDateofYYYY_MM_DD(String dateStr ){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
//        //String s = "2023-01-01"; // 1677600000000  1675180800000   1672502400000
//        String s = "2023-01-31"; // 1680192000000   1677513600000    1675094400000
//        //res = simpleDateFormat.format(date);
        long time = 0;
        try {
            Date parse = simpleDateFormat.parse(dateStr);
            time = parse.getTime();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        if(time == 0){
            throw  new RuntimeException("时间转换异常");
        }
//        String format = simpleDateFormat.format(time);
//        System.out.println(format);
//        System.out.println(time);
        return time;
    }

    public static void main(String[] args) {
        Long longDateofYYYY_mm_dd1 = getLongDateofYYYY_MM_DD("2023-04-01");
        Long longDateofYYYY_mm_dd = getLongDateofYYYY_MM_DD("2023-04-30");
        System.out.println(longDateofYYYY_mm_dd1);
        System.out.println(longDateofYYYY_mm_dd);
        String convertDate = getConvertDate(getBeginTimeOfDateLeft(new Date()));
        System.out.println("==####定时刷新标签打印Do单号,beginDate:"+convertDate);
    }
    /**
     * 日期转换处理（对当前时间增加或减少amount分钟）
     * @param amount
     * @return
     */
    public static Date dateConvert(int amount){
        Calendar beforeTime = Calendar.getInstance();
        beforeTime.add(Calendar.MINUTE,amount);
        return beforeTime.getTime();
    }

    /**
     * 将字符串转为yyyy-MM-dd HH:mm:ss格式的Date对象
     * @param date
     * @return
     */
    public static Date parseDatetime(String date){
        SimpleDateFormat t = new SimpleDateFormat(DEFAULT_DATETIME_PATTERN);
        try {
            Date s = t.parse(date);
            return s;
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取当前日期的 00:00:00
     * 同时往前45天
     * @param date
     * @return
     */
    public static Date getBeginTimeOfDateLeft(final Date date) {
        Date beginTime = null;
        if (date != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            setBeginTime(calendar);
            calendar.add(Calendar.DATE,-45);
            beginTime = calendar.getTime();
        }
        return beginTime;
    }

    /**
     * <p>
     * Sets time 00:00:00
     * </p>
     *
     * @param calendar
     *            may be null
     */
    private static void setBeginTime(final Calendar calendar) {
        if (calendar != null) {
            calendar.set(Calendar.HOUR_OF_DAY, ZERO);
            calendar.set(Calendar.MINUTE, ZERO);
            calendar.set(Calendar.SECOND, ZERO);
            calendar.set(Calendar.MILLISECOND, ZERO);
        }
    }

    /**
     * 获取日期的字符串格式
     * @param date
     * @return
     */
    public static String getConvertDate(Date date) {
        Date zero = getToday(date);
        return DateUtil.formatDate(zero, DateUtil.DEFAULT_DATETIME_PATTERN);
    }

    public static Date getToday(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date zero = calendar.getTime();
        return zero;
    }

    /**
     * <p>
     * Formats a date/time/timestamp into a specific pattern.
     * </p>
     *
     * @param date
     *            the date to format, may be null
     * @param pattern
     *            the pattern to use to format the date, may be null
     * @return the formatted date or null
     */
    public static String formatDate(final Date date, final String pattern) {
        String str = null;
        if (date != null && StringUtils.isNotBlank(pattern)) {
            str = DateFormatUtils.format(date, pattern);
        }
        return str;
    }
}
