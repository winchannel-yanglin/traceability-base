package com.winchannel.traceability.commons.util;


import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description: 类型转换
 * @date 2021/4/259:44
 */
public class TypeUtil {


    // Object转Integer
    public static Integer ObjToInteger(Object obj) {
        Integer integer = null;
        try {
            integer = Integer.valueOf(obj.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return integer;
    }
    // 字符串转Integer
    public static Integer StrToInteger(String str) {
        Integer integer = null;
        try {
            integer = Integer.valueOf(str);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return integer;
    }
    // 字符串转Double
    public static Double StrToDouble(String str) {
        Double double1 = 0.00;
        try {
            double1 = Double.parseDouble(str);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return double1;
    }
    // 字符串转时间戳
    public static Timestamp StrToTimeStamp(String str) {
        Timestamp timestamp = null;
        try {
            timestamp = Timestamp.valueOf(str);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return timestamp;
    }
    // 字符串转BigDecimal
    public static BigDecimal StrTiBigdecimal(String str) {
        BigDecimal bigDecimal = null;
        try {
            bigDecimal = new BigDecimal(str);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bigDecimal;
    }

    // list转''字符串
    public static String listToString(List<String> list) {
        String result="";
        try {
            result = list.stream().map(s -> "\'" + s + "\'").collect(Collectors.joining(", "));
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
