package com.winchannel.traceability.business.util;

import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmOperationRecord;
import com.winchannel.traceability.commons.domain.traceability.model.TraceProdMaterial;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Auther: 你的名字
 * @Date: 2021/07/07/18:48
 * @Description:
 */
@Slf4j
public class TxtUtil {

    public static List<TraceProdMaterial> dataTransmission(File file) {
        List<TraceProdMaterial> traceProdMaterialList = new ArrayList<>();
//        String result=null ;
        String[] result=null ;
        try{
            BufferedReader br = new BufferedReader(new FileReader(file));//构造一个BufferedReader类来读取文件
//            result =br.readLine();
            while (true){
                String line = br.readLine();
                if (line == null || "".equals(line)){
                    break;
                }else {
                    result = line.split("\\s+",-1);
                    TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
                    traceProdMaterial.setTireSerialNo(result[0]);
                    traceProdMaterial.setMaterialNo(result[1]);
                    if (result.length==3) {
                        traceProdMaterial.setProductionWeek(result[2]);
                    }
                    traceProdMaterialList.add(traceProdMaterial);
                }
            }
//            if (br.readLine()!=null || !"".equals(br.readLine())) {
//                result = br.readLine().split("\\s+");
//                TraceProdMaterial traceProdMaterial = new TraceProdMaterial();
//                traceProdMaterial.setTireSerialNo(result[1]);
//                traceProdMaterial.setMaterialNo(result[2]);
//                traceProdMaterial.setProductionWeek(result[3]);
//                traceProdMaterialList.add(traceProdMaterial);
//            }
            br.close();
        }catch(Exception e){
            e.printStackTrace();
        }
//        System.out.println(result);
//        for (String s : result) {
//            System.out.println(s);
//        }
        traceProdMaterialList.remove(traceProdMaterialList.get(0));
        for (TraceProdMaterial traceProdMaterial : traceProdMaterialList) {
            System.out.println(traceProdMaterial.toString());
        }
        return traceProdMaterialList;
    }



    public static List<TraceMdmOperationRecord> dataTraceMdmOperationRecord(File file) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<TraceMdmOperationRecord> traceProdMaterialList = new ArrayList<>();
        String[] result=null ;
        try{
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file),
                    "UTF-8"));//构造一个BufferedReader类来读取文件
            //BufferedReader br = new BufferedReader(new FileReader(file));//构造一个BufferedReader类来读取文件
            while (true){
                String line = br.readLine();
                if (line == null || "".equals(line)){
                    break;
                }else {
                    result = line.split(",");
                    List<String> qrCodeList = Arrays.asList(result);
                    log.info("TxtUtil-dataTraceMdmOperationRecord result:"+qrCodeList);
                    TraceMdmOperationRecord traceMdmOperationRecord = new TraceMdmOperationRecord();
                    traceMdmOperationRecord.setOrderNo(result[0]);
                    traceMdmOperationRecord.setRetailerName(result[1]);
                    traceMdmOperationRecord.setQuantity(result[2]);
                    log.info("TxtUtil-dataTraceMdmOperationRecord result[3]:"+result[3]);
                    traceMdmOperationRecord.setBeadBarcode(result[3]);
                    traceMdmOperationRecord.setQrCode(result[4]);
                    traceMdmOperationRecord.setSkuCode(result[5]);
                    traceMdmOperationRecord.setSkuName(result[6]);
                    traceMdmOperationRecord.setSuccessFlag(result[7]);
                    traceMdmOperationRecord.setFailDescribe(result[8]);
                    traceMdmOperationRecord.setSkuNum(result[9]);
                    traceMdmOperationRecord.setSaveTime(result[10]);
                    traceProdMaterialList.add(traceMdmOperationRecord);
                }
            }
            br.close();
        }catch(Exception e){
            e.printStackTrace();
        }
        //traceProdMaterialList.remove(traceProdMaterialList.get(0));
        return traceProdMaterialList;
    }

    public static void main(String[] args) {
      // File file = new File("C:\\Users\\admin\\Documents\\WeChat Files\\wxid_lg2ez4qaokms22\\FileStorage\\File\\2021-07\\qwer.txt");
       File file = new File("F:\\csljs\\user123456_104283_沈阳易天天商贸有限公司_20220222150800.txt");

        List<TraceMdmOperationRecord> traceMdmOperationRecords = dataTraceMdmOperationRecord(file);
        System.out.println(traceMdmOperationRecords.toString());
    }

}
