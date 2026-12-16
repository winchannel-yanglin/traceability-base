package com.winchannel.traceability.business.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.FileUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/6/1616:32
 */
@Slf4j
public class CSVUtils {
    private static final String FIX="\uFEFF";
    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            List<String> content = Arrays.asList(list.get(i).split(","));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("tireSerialNo",content.get(0));
                callLogInfo.put("materialNo",content.get(1));
                callLogInfo.put("productionWeek",content.get(2));
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }
    /**
     * 读文件数据
     */
    public static List<String> getSource(byte[] bate) throws  IOException {
        BufferedReader br = null;
        ByteArrayInputStream fis=null;
        InputStreamReader isr = null;
        try {
            fis = new ByteArrayInputStream(bate);
            //指定以UTF-8编码读入
            isr = new InputStreamReader(fis,"UTF-8");
            br = new BufferedReader(isr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String line;
        String everyLine ;
        List<String> allString = new ArrayList<>();
        try {
            //读取到的内容给line变量
            while ((line = br.readLine()) != null){
                everyLine = line;
                allString.add(everyLine);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            if(fis != null){
                fis.close();
            }
            if(isr != null){
                isr.close();
            }
        }
        return allString;
    }

    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getPattResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            List<String> content = Arrays.asList(list.get(i).split(","));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("tireSapCode",content.get(0));
                callLogInfo.put("lableCode",content.get(1));
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }


    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getQrCodeResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            List<String> content = Arrays.asList(list.get(i).split(","));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("lableCode",content.get(0));
                callLogInfo.put("qrCode",content.get(1));
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }

    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getMaterResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            //TODO 产品原料主数据解析优化，使用 split(",", -1)，防止拆分后空格导致数组下表越界异常
            List<String> content = Arrays.asList(list.get(i).split(",",-1));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("createdTime",content.get(0));
                callLogInfo.put("materialNo",content.get(1));
                callLogInfo.put("batch",content.get(2));
                callLogInfo.put("prodName",content.get(3));
                callLogInfo.put("tireSerialNo",content.get(4));
                callLogInfo.put("productionWeek",content.get(5));
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }



    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getQrMaterResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            List<String> content = Arrays.asList((list.get(i)).split(",",-1));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("ROWID",content.get(0));
                callLogInfo.put("BARCODE",content.get(1));
                callLogInfo.put("QRCODE",content.get(2));
                callLogInfo.put("REPLQRCODE",content.get(3));
                callLogInfo.put("GYDONUMBER",content.get(4));
                callLogInfo.put("SHIPNUMBER3PL",content.get(5));
                callLogInfo.put("SAPMATCODE",content.get(6));
                callLogInfo.put("TIMESTAMP",content.get(7));
                callLogInfo.put("TIMEZONE",content.get(8));
                if (content.size() > 9) {
                    callLogInfo.put("SOLDTO", content.get(9));
                }
                if (content.size() > 10) {
                    callLogInfo.put("RTMORDER", content.get(10));
                }
                if (content.size() > 11) {
                    callLogInfo.put("STATUS", content.get(11));
                }
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }


    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getlableQrcodeResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            //TODO QR与标签SFTP主数据解析优化，使用 split(",", -1)，防止拆分后空格导致数组下表越界异常
            List<String> content = Arrays.asList(list.get(i).split(",",-1));
            try{
                // 当没有添加额外参数时
                if(content!=null){
                    callLogInfo = new HashMap();
                    callLogInfo.put("date",content.get(0));
                    callLogInfo.put("vendor",content.get(1));
                    callLogInfo.put("qrCode",content.get(2));
                    callLogInfo.put("labelCode",content.get(3));
                    callLogInfo.put("size",content.get(4));
                    callLogInfo.put("load",content.get(5));
                    callLogInfo.put("pattern",content.get(6));
                    allString.add(callLogInfo);
                }
            }catch (Exception e){
                log.error("==####downloadSftp-getlableQrcodeResource，SFTP标签文件数据解析异常，存在异常数据，errorData：{}",list.get(i));
                log.error("==####downloadSftp-getlableQrcodeResource，SFTP标签文件数据解析异常msg:{}，e：{}",e.getMessage(),e);
            }
        }
        return  allString;
    }
    /**
     * 获取csv文件内容
     * @return 对象list
     */
    public static List<Map<String,Object>> getLablePatternResource(byte[] bate) throws IOException {
        List<Map<String,Object>> allString = new ArrayList();
        Map<String,Object> callLogInfo ;
        List<String> list = new ArrayList();
        // 获取文件内容
        list = getSource(bate);
        // 获取文件表头
        List<String> title = Arrays.asList(list.get(0).split(","));
        String customerName = title.get(0).trim();
        String customerNo = title.get(1).trim();
        // 头部会带有"\uFEFF"值
        if(customerName.startsWith(FIX)){
            customerName = customerName.replace(FIX, "");
        }
        callLogInfo = new HashMap();
        //去掉表头
//        callLogInfo.put("param1",customerName);
//        callLogInfo.put("param2",customerNo);
//        allString.add(callLogInfo);

        list.remove(0);
        // 循环内容
        for(int i = 0; i<list.size();i++){
            //TODO 标签主数据解析优化，使用 split(",", -1)，防止拆分后空格导致数组下表越界异常
            List<String> content = Arrays.asList(list.get(i).split(",",-1));
            // 当没有添加额外参数时
            if(content!=null){
                callLogInfo = new HashMap();
                callLogInfo.put("date",content.get(0));
                callLogInfo.put("plant",content.get(1));
                callLogInfo.put("labelCode",content.get(2));
                callLogInfo.put("material",content.get(3));
                allString.add(callLogInfo);
            }
        }
        return  allString;
    }
}
