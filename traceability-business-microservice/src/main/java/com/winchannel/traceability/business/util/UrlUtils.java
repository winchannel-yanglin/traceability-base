package com.winchannel.traceability.business.util;

/**
 * url截取
 */
public class UrlUtils {
    /**
     * 去掉url中的路径，留下请求参数部分
     *
     * @param strURL url地址
     * @return url请求参数部分
     */
    public static String TruncateUrlPage(String strURL) {
        String strAllParam = null;
        String[] arrSplit = null;

        strURL = strURL.trim();

        arrSplit = strURL.split("[?]");
        if (strURL.length() > 1) {
            if (arrSplit.length > 1) {
                if (arrSplit[1] != null) {
                    strAllParam = arrSplit[1];
                }
            }
        }

        return strAllParam.substring(2);
    }

    /**
     *  url校验  是https://qr.goodyear.com.cn这种格式的
     * @param url  请求路径
     * @return
     */
    public static Boolean getCheckUrl(String url) {
        String regex = "(((https|http)?://)?([a-z0-9]+[.])|(www.))"
                + "\\w+[.|\\/]([a-z0-9]{0,})?[[.]([a-z0-9]{0,})]+((/[\\S&&[^,;\u4E00-\u9FA5]]+)+)?([.][a-z0-9]{0,}+|/?)";//设置正则表达式
        return url.matches(regex);
    }

//    public static void main(String[] args) {
//        //System.out.println(TruncateUrlPage("https://qr.goodyear.com.cn/qr?q=01!1!CHN!aj4od8fn4l9sn57fk30cH2!j9df8d")); ;
//        String s = "https://qr.f";
//        System.out.println(getCheckUrl(s));
//        ;
//    }
}
