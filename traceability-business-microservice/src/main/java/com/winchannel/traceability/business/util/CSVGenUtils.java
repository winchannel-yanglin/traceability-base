package com.winchannel.traceability.business.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;

import java.io.*;
import java.util.*;

/**
 * @Auther: ly
 * @Date: 2022/07/  08/14:14
 * @Description: TODO
 */
@Slf4j
public class CSVGenUtils {
    /**
     * 生成为CVS文件
     * @param exportData
     *       源数据List
     * @param map
     *       csv文件的列表头map
     * @param outPutPath
     *       文件路径
     * @param fileName
     *       文件名称
     * @return
     */
    @SuppressWarnings("rawtypes")
    public static File createCSVFile(List exportData, LinkedHashMap map, String outPutPath,
                                     String fileName) {
        File csvFile = null;
        BufferedWriter csvFileOutputStream = null;
        try {
            File file = new File(outPutPath);
            if (!file.exists()) {
                file.mkdir();
            }
            //定义文件名格式并创建
            csvFile = File.createTempFile(fileName, ".csv", new File(outPutPath));
            System.out.println("csvFile：" + csvFile);
            // UTF-8使正确读取分隔符","
            //如果生产文件乱码，windows下用gbk，linux用UTF-8
            csvFileOutputStream = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(
                    csvFile), "UTF-8"), 1024);
            System.out.println("csvFileOutputStream：" + csvFileOutputStream);
            // 写入文件头部
            for (Iterator propertyIterator = map.entrySet().iterator(); propertyIterator.hasNext();) {
                java.util.Map.Entry propertyEntry = (java.util.Map.Entry) propertyIterator.next();
                csvFileOutputStream.write((String) propertyEntry.getValue() != null ? (String) propertyEntry.getValue() : "" );
                if (propertyIterator.hasNext()) {
                    csvFileOutputStream.write(",");
                }
            }
            csvFileOutputStream.newLine();
            // 写入文件内容
            for (Iterator iterator = exportData.iterator(); iterator.hasNext();) {
                Object row = (Object) iterator.next();
                for (Iterator propertyIterator = map.entrySet().iterator(); propertyIterator
                        .hasNext();) {
                    java.util.Map.Entry propertyEntry = (java.util.Map.Entry) propertyIterator
                            .next();
                    csvFileOutputStream.write((String) BeanUtils.getProperty(row,
                            (String) propertyEntry.getKey()));
                    if (propertyIterator.hasNext()) {
                        csvFileOutputStream.write(",");
                    }
                }
                if (iterator.hasNext()) {
                    csvFileOutputStream.newLine();
                }
            }
            csvFileOutputStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                csvFileOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return csvFile;
    }



    public static void main(String[] args) {
        List exportData = new ArrayList<Map>();
        Map row1 = new LinkedHashMap<String, String>();
        row1.put("1", "11");
        row1.put("2", "12");
        row1.put("3", "13");
        row1.put("4", "14");
        row1.put("5", "");
        row1.put("6", "");
        row1.put("7", "UTC+8");
        row1.put("8", "");
        row1.put("9", "");
        row1.put("10","");
        row1.put("11", "");
        row1.put("12", "");
        exportData.add(row1);
        row1 = new LinkedHashMap<String, String>();
        row1.put("1", "");
        row1.put("2", "22");
        row1.put("3", "23");
        row1.put("4", "24");
        row1.put("5", "");
        row1.put("6", "");
        row1.put("7", "UTC+8");
        row1.put("8", "");
        row1.put("9", "");
        row1.put("10","");
        row1.put("11", "");
        row1.put("12", "");
        exportData.add(row1);
        LinkedHashMap map = new LinkedHashMap();

        //设置列名
        map.put("1", "MATNR");
        map.put("2", "TIMESTAMP");
        map.put("3", "VBELN");
        map.put("4", "ZQRCODE");
        map.put("5", "ZREPLQR");
        map.put("6", "ZSHIP_DOC");
        map.put("7", "ZTIMEZONE");
        map.put("8", "ZTIRESN");
        map.put("9", "SOLDTO");
        map.put("10", "RTMORDER");
        map.put("11", "STATUS");
        map.put("12", "CPLTDFLAG");
        //这个文件上传到路径，可以配置在数据库从数据库读取，这样方便一些！
        String path = "D:/reateCSVFile/";

        //文件名=生产的文件名称+时间戳
        String fileName = "文件导出";
        File file = createCSVFile(exportData, map, path, fileName);
        String fileName2 = file.getName();
        System.out.println("文件名称：" + fileName2);
    }
}


