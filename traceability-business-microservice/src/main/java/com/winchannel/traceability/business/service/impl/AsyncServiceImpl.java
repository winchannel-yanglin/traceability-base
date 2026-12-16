package com.winchannel.traceability.business.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.mapper.OrderReceiptTransMapper;
import com.winchannel.traceability.business.service.AsyncService;
import com.winchannel.traceability.business.service.BaseCallRecordService;
import com.winchannel.traceability.business.service.TraceMdmManifestService;
import com.winchannel.traceability.business.util.NumberUtil;
import com.winchannel.traceability.business.util.WebServerUtil;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSpCreateInListDto;
import com.winchannel.traceability.commons.domain.traceability.model.BaseCallRecord;
import com.winchannel.traceability.commons.domain.traceability.model.OrderReceiptTrans;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmManifest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.FileOutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Component
public class AsyncServiceImpl implements AsyncService {
    @Value("${webserverconfig.username}")
    public String webServerUserName;
    @Value("${webserverconfig.password}")
    public String webServerPassWord;
    @Value("${webserverconfig.spCreateInUrl}")
    public String spCreateInUrl;
    @Value("${webserverconfig.gl}")
    public String webServerGl;
    @Value("${webserverconfig.url}")
    public String webServerUrl;
    @Autowired
    BaseCallRecordService baseCallRecordService;
    @Autowired
    TraceMdmManifestService traceMdmManifestService;
    @Autowired
    OrderReceiptTransMapper orderReceiptTransMapper;


//    @Override
//    public Map<String, String> getSapSynchronization(List<String> dnCodeList, Map<String, Long> skuMap, String groupingQrCode, String dnCodeType) {
//        String error = "Y";
//        Map<String, String> errorMap = new HashMap();
//        Map<String, String> dnCodeErrorMap = new HashMap();
//        long startTime = System.currentTimeMillis();
//        Map<String, Integer> sumMap = new HashMap<>();
//        Map<String,List<GetSpCreateInListDto>>  webserverByDnCodeMap = new HashMap();
//        List<TraceMdmManifest> mdmManifestList = new ArrayList<>();
//        List<GetSpCreateInListDto>  webserverByDnCodeList = new ArrayList<>();
//        for (String dnCode : dnCodeList) {
//            log.info("=================getWebserverByDnCode-------- start dnCode: " + dnCode);
//            webserverByDnCodeList = getWebserverByDnCode(dnCode, sumMap);
//            webserverByDnCodeMap.put(dnCode,webserverByDnCodeList);
//            if (webserverByDnCodeList.isEmpty()) {
//                log.info("=================getWebserverByDnCode-------- end error: ");
//                error = "E";
//                errorMap.put(error, Constant.MESSAGE.CODE_2085);
//                dnCodeErrorMap.put(dnCode,error);
//                break;
//            }else{
//                QueryWrapper traceMdmManifestQueryWrapper = new QueryWrapper();
//                traceMdmManifestQueryWrapper.eq("grouping_qr_code",groupingQrCode);
//                traceMdmManifestQueryWrapper.eq("gy_do_number",dnCode);
//                mdmManifestList = traceMdmManifestService.list(traceMdmManifestQueryWrapper);
//                webserverByDnCodeList = callSapDataProcessing(skuMap, mdmManifestList, webserverByDnCodeList, dnCodeType, groupingQrCode);
//                if (webserverByDnCodeList.isEmpty()) {
//                    log.info("=================getWebserverByDnCode---callSapDataProcessing-------- end error: ");
//                    error = "E";
//                    errorMap.put(error, Constant.MESSAGE.CODE_2086);
//                    dnCodeErrorMap.put(dnCode,error);
//                    break;
//                }
//            }
//            String makeXml = WebServerUtil.getSpCreateInList(webserverByDnCodeList);
//            log.info("=================getSapSynchronization-------- start makeXml: " + makeXml);
//            //WriteStringToFile("F:\\makeXml.xml",makeXml);
//            log.info("=================getSapSynchronization---getWebserver-------- 请求路径 spCreateInUrl " + spCreateInUrl);
//            log.info("=================getSapSynchronization---getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
//            //JSONObject jsonBean = JSONObject.parseObject("{\"MT_Goods_Receipt_Response_RTM_CN\":{\"DATA\":{\"MESSAGE\":\"GR Successful 5000220943 2021\",\"NUMBER\":\"999\",\"ID\":\"V7\",\"TYPE\":\"I\"}},\"responseCode\":200}");
//            JSONObject jsonBean = WebServerUtil.getWebserver(spCreateInUrl, webServerUserName, webServerPassWord, makeXml);
//            Object responseCode = jsonBean.get("responseCode");
//            log.info("=================getSapSynchronization--------jsonBean 返回数据 " + jsonBean);
//            log.info("=================getSapSynchronization--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
//            BaseCallRecord baseCallRecord = new BaseCallRecord();
//            baseCallRecord.setUrl(spCreateInUrl);
//            baseCallRecord.setRequestBody(makeXml);
//            baseCallRecord.setResponseBody(jsonBean.toString());
//            baseCallRecord.setGyDoNumber(dnCode);
//            baseCallRecord.setCompleteFlag("0");
//            baseCallRecord.setGroupingQrCode(groupingQrCode);
//            if (Objects.isNull(responseCode) || !responseCode.equals(BusinessCode.CODE_200)) {
//                error = "E";
//                baseCallRecord.setCompleteFlag("1");
//                this.baseCallRecordService.save(baseCallRecord);
//                errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
//                dnCodeErrorMap.put(dnCode,error);
//                break;
//            } else {
//                String type = "";
//                JSONObject data = new JSONObject();
//                JSONObject data1 = jsonBean.getJSONObject("MT_Goods_Receipt_Response_RTM_CN");
//                Object line = data1.get("DATA");
//                if (line instanceof JSONArray) {
//                    JSONArray array = (JSONArray) line;
//                    for (Object o : array) {
//                        JSONObject x1 = (JSONObject) o;
//                        if ("E".equals(x1.get("TYPE").toString())) {
//                            data = x1;
//                            break;
//                        }
//                    }
//                } else {
//                    data = (JSONObject) line;
//                }
//                if (!Objects.isNull(data.get("TYPE"))) {
//                    type = data.get("TYPE").toString();
//                }
//                if ("E".equalsIgnoreCase(type)) {
//                    error = "E";
//                    errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
//                    dnCodeErrorMap.put(dnCode,error);
//                    baseCallRecord.setCompleteFlag("1");
//                }
//                this.baseCallRecordService.save(baseCallRecord);
//                log.info("=================getSapSynchronization------- 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
//                if ("E".equals(error)) {
//                    break;
//                }
//            }
//        }
//        //无推送数据
//        if(mdmManifestList.isEmpty()){
//            //开始添加货单记录
//            for (Map.Entry<String, List<GetSpCreateInListDto>> entry :webserverByDnCodeMap.entrySet()){
//                List<GetSpCreateInListDto> value = entry.getValue();
//                for (int i = 0; i <value.size() ; i++) {
//                    GetSpCreateInListDto x = value.get(i);
//                    if("E".equals(dnCodeErrorMap.get(x.getDnCode()))){
//                        log.info("=================getSapSynchronization-------traceMdmManifestService.saveOrUpdate type : E  dnCodeErrorMap :"+dnCodeErrorMap.get(x.getDnCode()));
//                        log.info("=================getSapSynchronization-------traceMdmManifestService.saveOrUpdate type : E  dnCode :"+x.getDnCode());
//                        break;
//                    }
//                    TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
//                    traceMdmManifest.setGyDoNumber(x.getDnCode());
//                    traceMdmManifest.setProdCode(x.getSkuCode());
//                    traceMdmManifest.setProdName(x.getSkuName());
//                    traceMdmManifest.setItemNo(x.getItemNo());
//                    traceMdmManifest.setProdNum(x.getSkuNum());
//                    traceMdmManifest.setActualProdNum(x.getSkuNums());
//                    traceMdmManifest.setGroupingQrCode(groupingQrCode);
//                    if(x.getSkuNum().equals(x.getSkuNums())){
//                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
//                    }else{
//                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO);
//                    }
//                    traceMdmManifestService.saveOrUpdate(traceMdmManifest);
//                }
//            }
//        }else{
//            //有推送数据
//            for (int i = 0; i < webserverByDnCodeList.size() ; i++) {
//                GetSpCreateInListDto getSpCreateInListDto = webserverByDnCodeList.get(i);
//                TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
//                traceMdmManifest.setId(getSpCreateInListDto.getId());
//                traceMdmManifest.setActualProdNum(getSpCreateInListDto.getActualProdNumInteger());
//                if(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO.equals(getSpCreateInListDto.getCompleteFlag())){
//                    if(getSpCreateInListDto.getSkuNum().equals(getSpCreateInListDto.getActualProdNumInteger())){
//                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
//                    }
//                    traceMdmManifestService.updateById(traceMdmManifest);
//                }
//            }
//        }
//        if (!errorMap.containsKey("E")) {
//            errorMap.put(error, "");
//        }
//        return errorMap;
//    }

    /**
     *
     * @param dnCodeList  全量 发货单号
     * @param skuMap   货单对应溯源西东的实际数量
     * @param groupingQrCode  传入的货单号可能是wa开头或477开头
     * @param dnCodeType  区分是中外运或sap单号标识
     * @param --dnCodeMap   根据货单号取出中外运单号集合
     * @return
     */
    @Override
    public Map<String, String> getSapSynchronization(List<String> dnCodeList, Map<String, Long> skuMap, String groupingQrCode, String dnCodeType) {
        String error = "Y";
        Map<String, String> errorMap = new HashMap();
        Map<String, String> dnCodeErrorMap = new HashMap();
        long startTime = System.currentTimeMillis();
        Map<String, Integer> sumMap = new HashMap<>();
        List<TraceMdmManifest> mdmManifestList = new ArrayList<>();
        List<GetSpCreateInListDto>  getSpCreateInListDtos1 = new ArrayList<>();
        for (String dnCode : dnCodeList) {
            log.info("=================getWebserverByDnCode-------- start dnCode: " + dnCode);
            List<GetSpCreateInListDto> webserverByDnCodeList = getWebserverByDnCode(dnCode, sumMap);
            if (webserverByDnCodeList.isEmpty()) {
                log.info("=================getWebserverByDnCode-------- end error: ");
                error = "E";
                errorMap.put(error, Constant.MESSAGE.CODE_2085);
                dnCodeErrorMap.put(dnCode,error);
                break;
            }else{
                QueryWrapper traceMdmManifestQueryWrapper = new QueryWrapper();
                traceMdmManifestQueryWrapper.eq("grouping_qr_code",groupingQrCode);
                traceMdmManifestQueryWrapper.eq("gy_do_number",dnCode);
                mdmManifestList = traceMdmManifestService.list(traceMdmManifestQueryWrapper);
                getSpCreateInListDtos1 = callSapDataProcessing(skuMap, mdmManifestList, webserverByDnCodeList, dnCodeType, groupingQrCode);
                if (getSpCreateInListDtos1.isEmpty()) {
                    log.info("=================getWebserverByDnCode---callSapDataProcessing-----getSpCreateInListDtos1------- end continue: "+dnCode);
                    continue;
                }
            }
            String makeXml = WebServerUtil.getSpCreateInList(getSpCreateInListDtos1);
            log.info("=================getSapSynchronization-------- start makeXml: " + makeXml);
            //WriteStringToFile("F:\\makeXml.xml",makeXml);
            log.info("=================getSapSynchronization---getWebserver-------- 请求路径 spCreateInUrl " + spCreateInUrl);
            // log.info("=================getSapSynchronization---getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
            JSONObject jsonBean = WebServerUtil.getWebserver(spCreateInUrl, webServerUserName, webServerPassWord, makeXml);
            Object responseCode = jsonBean.get("responseCode");
            log.info("=================getSapSynchronization--------jsonBean 返回数据 " + jsonBean);
            log.info("=================getSapSynchronization--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
            BaseCallRecord baseCallRecord = new BaseCallRecord();
            baseCallRecord.setUrl(spCreateInUrl);
            baseCallRecord.setRequestBody(makeXml);
            baseCallRecord.setResponseBody(jsonBean.toString());
            baseCallRecord.setGyDoNumber(dnCode);
            baseCallRecord.setCompleteFlag("0");
            baseCallRecord.setGroupingQrCode(groupingQrCode);
            if (Objects.isNull(responseCode) || !responseCode.equals(BusinessCode.CODE_200)) {
                error = "E";
                baseCallRecord.setCompleteFlag("1");
                this.baseCallRecordService.save(baseCallRecord);
                errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
                dnCodeErrorMap.put(dnCode,error);
                break;
            } else {
                String type = "";
                JSONObject data = new JSONObject();
                JSONObject data1 = jsonBean.getJSONObject("MT_Goods_Receipt_Response_RTM_CN");
                Object line = data1.get("DATA");
                if (line instanceof JSONArray) {
                    JSONArray array = (JSONArray) line;
                    for (Object o : array) {
                        JSONObject x1 = (JSONObject) o;
                        if ("E".equals(x1.get("TYPE").toString())) {
                            data = x1;
                            break;
                        }
                    }
                } else {
                    data = (JSONObject) line;
                }
                if (!Objects.isNull(data.get("TYPE"))) {
                    type = data.get("TYPE").toString();
                }
                if ("E".equalsIgnoreCase(type)) {
                    error = "E";
                    errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
                    dnCodeErrorMap.put(dnCode,error);
                    baseCallRecord.setCompleteFlag("1");
                }
                this.baseCallRecordService.save(baseCallRecord);
                log.info("=================getSapSynchronization------- 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
                if ("E".equals(error)) {
                    break;
                }
            }
            //动态统计当前库存表无数据就新增
            if(mdmManifestList.isEmpty()){
                webserverByDnCodeList.forEach(x->{
                    TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
                    traceMdmManifest.setGyDoNumber(x.getDnCode());
                    traceMdmManifest.setProdCode(x.getSkuCode());
                    traceMdmManifest.setProdName(x.getSkuName());
                    traceMdmManifest.setItemNo(x.getItemNo());
                    traceMdmManifest.setProdNum(x.getSkuNum());
                    traceMdmManifest.setActualProdNum(x.getSkuNums());
                    traceMdmManifest.setGroupingQrCode(groupingQrCode);
                    if(x.getSkuNum().equals(x.getSkuNums())){
                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
                    }else{
                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO);
                    }
                    traceMdmManifestService.saveOrUpdate(traceMdmManifest);
                });
            }else{
                //动态统计当前库存表有数据就更新
                getSpCreateInListDtos1.forEach(x->{
                    TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
                    traceMdmManifest.setId(x.getId());
                    traceMdmManifest.setActualProdNum(x.getActualProdNumInteger());
                    if(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO.equals(x.getCompleteFlag())){
                        if(x.getSkuNum().equals(x.getActualProdNumInteger())){
                            traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
                        }
                        traceMdmManifestService.updateById(traceMdmManifest);
                    }
                });
            }
        }
        if (!errorMap.containsKey("E")) {
            errorMap.put(error, "");
        }
        return errorMap;
    }

    public Map<String, String> getSapSynchronizationNew(List<String> dnCodeList, Map<String, Long> skuMap, String groupingQrCode, String dnCodeType) {
        String error = "Y";
        Map<String, String> errorMap = new HashMap<>();
        //包含正确的信息和错误的信息
        Map<String, String> dnCodeErrorMap = new HashMap<>();
        //推送成功的单号
        Set<String> successData = new HashSet<>();
        // 推送失败的单号
        Set<String> errorData = new HashSet<>();
        long startTime = System.currentTimeMillis();
        Map<String, Integer> sumMap = new HashMap<>();
        List<TraceMdmManifest> mdmManifestList = new ArrayList<>();
        List<GetSpCreateInListDto>  getSpCreateInListDtos1 = new ArrayList<>();
        for (String dnCode : dnCodeList) {
            log.info("=================getWebserverByDnCode-------- start dnCode: " + dnCode);

            //获取DO单收货唯一标识
            Long transId = null;
            QueryWrapper<OrderReceiptTrans> qw = new QueryWrapper<>();
            qw.eq("gy_do_number",dnCode);
            List<OrderReceiptTrans> receiptTransList = orderReceiptTransMapper.selectList(qw);
            if(!CollectionUtils.isEmpty(receiptTransList)){
                transId = receiptTransList.get(0).getTransId();
            }else{
                transId = NumberUtil.getRandomNumber();
                OrderReceiptTrans orderReceiptTrans = new OrderReceiptTrans();
                orderReceiptTrans.setTransId(transId);
                orderReceiptTrans.setGyDoNumber(dnCode);
                orderReceiptTransMapper.insert(orderReceiptTrans);
            }
            log.info("==####getSapSynchronizationNew，SAP收货请求标识:{}",transId);

            List<GetSpCreateInListDto> webserverByDnCodeList = getWebserverByDnCode(dnCode, sumMap);
            if (webserverByDnCodeList.isEmpty()) {
                log.info("=================getWebserverByDnCode-------- end error: ");
                error = "E";
                errorMap.put(error, Constant.MESSAGE.CODE_2085);
                dnCodeErrorMap.put(dnCode,error);
                //添加失败的单子
                errorData.add(dnCode);
                continue;
            }else{
                QueryWrapper traceMdmManifestQueryWrapper = new QueryWrapper();
                traceMdmManifestQueryWrapper.eq("grouping_qr_code",groupingQrCode);
                traceMdmManifestQueryWrapper.eq("gy_do_number",dnCode);
                mdmManifestList = traceMdmManifestService.list(traceMdmManifestQueryWrapper);
                getSpCreateInListDtos1 = callSapDataProcessing(skuMap, mdmManifestList, webserverByDnCodeList, dnCodeType, groupingQrCode);
                if (getSpCreateInListDtos1.isEmpty()) {
                    log.info("=================getWebserverByDnCode---callSapDataProcessing-----getSpCreateInListDtos1------- end continue: "+dnCode);
                    errorData.add(dnCode);
                    continue;
                }
            }
//            String makeXml = WebServerUtil.getSpCreateInList(getSpCreateInListDtos1);
            String makeXml = WebServerUtil.getSpCreateInListNew(getSpCreateInListDtos1,transId);
            log.info("=================getSapSynchronization-------- start makeXml: " + makeXml);
            log.info("=================getSapSynchronization---getWebserver-------- 请求路径 spCreateInUrl " + spCreateInUrl);
            // log.info("=================getSapSynchronization---getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
            JSONObject jsonBean = WebServerUtil.getWebserver(spCreateInUrl, webServerUserName, webServerPassWord, makeXml);
            Object responseCode = jsonBean.get("responseCode");
            log.info("=================getSapSynchronization--------jsonBean 返回数据 " + jsonBean);
            log.info("=================getSapSynchronization--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
            BaseCallRecord baseCallRecord = new BaseCallRecord();
            baseCallRecord.setUrl(spCreateInUrl);
            baseCallRecord.setRequestBody(makeXml);
            baseCallRecord.setResponseBody(jsonBean.toString());
            baseCallRecord.setGyDoNumber(dnCode);
            baseCallRecord.setCompleteFlag("0");
            baseCallRecord.setGroupingQrCode(groupingQrCode);
            if (Objects.isNull(responseCode) || !responseCode.equals(BusinessCode.CODE_200)) {
                error = "E";
                baseCallRecord.setCompleteFlag("1");
                this.baseCallRecordService.save(baseCallRecord);
                errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
                dnCodeErrorMap.put(dnCode,error);
                //保存错误信息
                errorData.add(dnCode);
                continue;
            } else {
                String type = "";
                JSONObject data = new JSONObject();
                JSONObject data1 = jsonBean.getJSONObject("MT_Goods_Receipt_Response_RTM_CN");
                Object line = data1.get("DATA");
                if (line instanceof JSONArray) {
                    JSONArray array = (JSONArray) line;
                    for (Object o : array) {
                        JSONObject x1 = (JSONObject) o;
                        if ("E".equals(x1.get("TYPE").toString())) {
                            data = x1;
                            // 保存错误信息
                            errorData.add(dnCode);
                            break;
                        }
                    }
                } else {
                    data = (JSONObject) line;
                }
                if (!Objects.isNull(data.get("TYPE"))) {
                    type = data.get("TYPE").toString();
                }
                if ("E".equalsIgnoreCase(type)) {
                    error = "E";
                    errorMap.put(error, "SAP单号:" + dnCode + Constant.MESSAGE.CODE_2077);
                    dnCodeErrorMap.put(dnCode,error);
                    baseCallRecord.setCompleteFlag("1");
                }
                this.baseCallRecordService.save(baseCallRecord);
                log.info("=================getSapSynchronization------- 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
                if ("E".equals(error)) {
                    errorData.add(dnCode);
                    continue;
                }
            }
            //动态统计当前库存表无数据就新增
            if(mdmManifestList.isEmpty()){
                webserverByDnCodeList.forEach(x->{
                    TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
                    traceMdmManifest.setGyDoNumber(x.getDnCode());
                    traceMdmManifest.setProdCode(x.getSkuCode());
                    traceMdmManifest.setProdName(x.getSkuName());
                    traceMdmManifest.setItemNo(x.getItemNo());
                    traceMdmManifest.setProdNum(x.getSkuNum());
                    traceMdmManifest.setActualProdNum(x.getSkuNums());
                    traceMdmManifest.setGroupingQrCode(groupingQrCode);
                    if(x.getSkuNum().equals(x.getSkuNums())){
                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
                    }else{
                        traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO);
                    }
                    traceMdmManifestService.saveOrUpdate(traceMdmManifest);
                });
            }else{
                //动态统计当前库存表有数据就更新
                getSpCreateInListDtos1.forEach(x->{
                    TraceMdmManifest traceMdmManifest = new TraceMdmManifest();
                    traceMdmManifest.setId(x.getId());
                    traceMdmManifest.setActualProdNum(x.getActualProdNumInteger());
                    if(Constant.MDMMANIFESTFLAG.MDMMANIFEST_NO.equals(x.getCompleteFlag())){
                        if(x.getSkuNum().equals(x.getActualProdNumInteger())){
                            traceMdmManifest.setCompleteFlag(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES);
                        }
                        traceMdmManifestService.updateById(traceMdmManifest);
                    }
                });
            }
            //调用sap成功(并且处理成功)
            successData.add(dnCode);
        }
        if (!errorMap.containsKey("E")) {
            errorMap.put(error, "");
        }else{
            errorMap.put("errorData",String.join(",",errorData));
            errorMap.put("successData",String.join(",",successData));
        }
        return errorMap;
    }

    /**
     * 根据货单调用sap获取信息并且查询当前系统对应的sku数量
     *
     * @param dnCode
     * @return
     */
    public List<GetSpCreateInListDto> getWebserverByDnCode(String dnCode, Map<String, Integer> skuMap) {
        long startTime = System.currentTimeMillis();
        JSONArray jsonArray = new JSONArray();
        List<GetSpCreateInListDto> getSpCreateInListDtoList = new ArrayList<GetSpCreateInListDto>();
        Map<String, Object> todoInfo = new HashMap<>();
        todoInfo.put("SAP_DO_NO", dnCode);
        todoInfo.put("GL", webServerGl);
        String makeXml = WebServerUtil.getMakeXml(todoInfo);
        log.info("=================getWebserver-------- 请求路径 webServerUrl " + webServerUrl);
        // log.info("=================getWebserver-------- 请求账号密码 " + "userName: " + webServerUserName + " passWord: " + webServerPassWord);
        JSONObject jsonBean = WebServerUtil.getWebserver(webServerUrl, webServerUserName, webServerPassWord, makeXml);
        log.info("=================getSapDnCodeList--------jsonBean 返回数据 " + jsonBean);
        log.info("=================getSapDnCodeList--------getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
        if (jsonBean.isEmpty() ||!jsonBean.get("responseCode").equals(BusinessCode.CODE_200)) {
            return getSpCreateInListDtoList;
        }
        JSONObject cn = jsonBean.getJSONObject("MT_Delivery_Query_Response_RTM_CN");
        Object line = cn.get("Line");
        if (line instanceof JSONArray) {
            jsonArray = (JSONArray) line;
        } else {
            JSONObject line1 = (JSONObject) line;
            if (line1.get("SAP_MATERIAL").toString().equalsIgnoreCase("ERROR")) {
                log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeList ERROR" + line1.get("SAP_DESC").toString());
                return getSpCreateInListDtoList;
            }
            jsonArray.add(line1);
        }
        if (jsonArray.isEmpty()) {
            log.error("TraceMdmQrCodeServiceImpl-getSapDnCodeList jsonArray is null");
            return getSpCreateInListDtoList;
        }
        Integer sum = 0;
        for (int i = 0; i < jsonArray.size(); i++) {
            GetSpCreateInListDto getSpCreateInListDto = new GetSpCreateInListDto();
            JSONObject js1 = (JSONObject) jsonArray.get(i);
            //skuCode
            String sap_material = js1.get("SAP_MATERIAL").toString();
            getSpCreateInListDto.setDnCode(dnCode);
            //LINE_ITM
            getSpCreateInListDto.setItemNo(js1.get("LINE_ITM").toString());
            //skuCode
            getSpCreateInListDto.setSkuCode(sap_material);
            //sku名称
            getSpCreateInListDto.setSkuName(js1.get("SAP_DESC").toString());
            //sku当前数量
            String qty = js1.get("QTY").toString();
            String skuNum = qty.substring(0, qty.indexOf("."));
            Integer integer = Integer.parseInt(skuNum);
            getSpCreateInListDto.setSkuNum(qty);
            getSpCreateInListDto.setSkuNums(qty);
            getSpCreateInListDtoList.add(getSpCreateInListDto);
            sum += integer;
        }
        skuMap.put(dnCode, sum);
        return getSpCreateInListDtoList;
    }


    public void WriteStringToFile(String filePath, String s) {
        try {
            FileOutputStream fos = new FileOutputStream(filePath);
            fos.write(s.getBytes());
            fos.close();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    /**
     *
     * @param skuMap 溯源库中sku对应的数量
     * @param mdmManifestList  记录表中推送sap的历史数量
     * @param webserverByDnCodeList  调用sap查询的当前货单数量
     * @param dnCodeType  货单类型中外运或sap
     * @param groupingQrCode 中外运货单
     */
    public List<GetSpCreateInListDto> callSapDataProcessing(Map<String, Long> skuMap,List<TraceMdmManifest> mdmManifestList,List<GetSpCreateInListDto> webserverByDnCodeList,String dnCodeType,String groupingQrCode) {
        //sku数量
        Integer Num = 0;
        String dnCode = "";
        //记录sku是否出现集合
        List<String> skuList = new ArrayList();
        log.info("----------------------------callSapDataProcessing-----dnCodeType--------------------------"+dnCodeType);
        //无历史数据
        if (mdmManifestList.isEmpty()) {
            log.info("----------------------------callSapDataProcessing-----mdmManifestList is null--------------------------");
            for (int i = 0; i < webserverByDnCodeList.size(); i++) {
                GetSpCreateInListDto getSpCreateInListDto = webserverByDnCodeList.get(i);
                //取出当前sku在溯源的实际数量
                if (Constant.DNCODETYPE.DNCODETYPE_WY.equals(dnCodeType)) {
                    dnCode = groupingQrCode+"_" + getSpCreateInListDto.getDnCode() +"_"+ getSpCreateInListDto.getSkuCode();
                    log.info("---------------------mdmManifestList is null-------callSapDataProcessing-----zwDnCode--------------------------"+dnCode);
                    //外运单号对应sap单号下的sku数量
                    Long aLong = skuMap.get(dnCode);
                    log.info("---------------------mdmManifestList is null-------callSapDataProcessing-----aLong--------------------------"+aLong);
                    if(Objects.isNull(aLong)){
                        continue;
                    }
                    Num = Integer.valueOf(aLong.toString());
                } else {
                    dnCode = getSpCreateInListDto.getDnCode() +"_"+ getSpCreateInListDto.getSkuCode();
                    //sap单号下的sku数量
                    Long aLong = skuMap.get(dnCode);
                    if(Objects.isNull(aLong)){
                        continue;
                    }
                    Num = Integer.valueOf(aLong.toString());
                }
                //取出当前sku的数量
                String skuNums = getSpCreateInListDto.getSkuNums();
                Integer skuNumsInteger = Integer.valueOf(skuNums.substring(0, skuNums.indexOf(".")));
                //溯源实际数量减去sap查出来的数量小于0赋值溯源实际数量
                if(Num>0){
                    if ((Num - skuNumsInteger) <=0) {
                        getSpCreateInListDto.setSkuNums(Num.toString()+".000");
                        skuMap.put(dnCode,0L);
                    }
                }else{
                    getSpCreateInListDto.setSkuNums("0.000");
                }
                //存入记录sku是否出现集合
                if (!skuList.contains(getSpCreateInListDto.getSkuCode())) {
                    skuList.add(getSpCreateInListDto.getSkuCode());
                }
            }
            //没有涉及到的sku赋值为0
            List<GetSpCreateInListDto> getSpCreateInList = webserverByDnCodeList.stream().filter(item -> !skuList.contains(item.getSkuCode())).collect(Collectors.toList());
            getSpCreateInList.forEach(x -> {
                x.setSkuNums("0.000");
            });
            List<GetSpCreateInListDto> webserverByDnCodeList_ = webserverByDnCodeList.stream().filter(item -> !item.getSkuNums().equals("0.000")).collect(Collectors.toList());
            return webserverByDnCodeList_;
        }
        log.info("----------------------------callSapDataProcessing-----mdmManifestList is not  null--------------------------");
        //有历史数据
        List<GetSpCreateInListDto> GetSpCreateInList= new ArrayList<>();
        for (int i = 0; i < mdmManifestList.size(); i++) {
            int actualNum = 0;
            GetSpCreateInListDto getSpCreateInListDto = new GetSpCreateInListDto();
            TraceMdmManifest traceMdmManifest = mdmManifestList.get(i);
            //取出当前sku在溯源的实际数量
            if (Constant.DNCODETYPE.DNCODETYPE_WY.equals(dnCodeType)) {
                String zwDnCode = groupingQrCode+"_"  + traceMdmManifest.getGyDoNumber()+"_"  + traceMdmManifest.getProdCode();
                log.info("----------------mdmManifestList is not  null------------callSapDataProcessing-----zwDnCode--------------------------"+zwDnCode);
                //外运单号对应sap单号下的sku数量
                Long aLong = skuMap.get(zwDnCode);
                log.info("---------------mdmManifestList is not  null-------------callSapDataProcessing------zwDnCode-----aLong-------------------------"+aLong);
                if(Objects.isNull(aLong)){
                    Num =0;
                }else{
                    Num = Integer.valueOf(aLong.toString());
                }
            } else {
                String spDnCode = traceMdmManifest.getGyDoNumber()+"_" + traceMdmManifest.getProdCode();
                log.info("------------mdmManifestList is not  null----------------callSapDataProcessing-----spDnCode--------------------------"+spDnCode);
                //sap单号下的sku数量
                Long aLong = skuMap.get(spDnCode);
                log.info("------------mdmManifestList is not  null----------------callSapDataProcessing------spDnCode-----aLong-------------------------"+aLong);
                if(Objects.isNull(aLong)){
                    Num =0;
                }else{
                    Num = Integer.valueOf(aLong.toString());
                }
            }
            //取出当前记录表中sku最大数量
            String skuNums = traceMdmManifest.getProdNum();
            Integer skuNumsInteger = Integer.valueOf(skuNums.substring(0, skuNums.indexOf(".")));
            //取出当前记录表中sku实际数量
            String actualProdNum = traceMdmManifest.getActualProdNum();
            Integer actualProdNumInteger = Integer.valueOf(actualProdNum.substring(0, actualProdNum.indexOf(".")));
            //出完赋值为0
            if(Constant.MDMMANIFESTFLAG.MDMMANIFEST_YES.equals(traceMdmManifest.getCompleteFlag())){
                traceMdmManifest.setActualProdNum("0.000");
            }else{
                //记录最大值-实际值 得出要推送的实际总值
                int skuNum_ = skuNumsInteger-actualProdNumInteger;
                //溯源sku现有值-记录实际值 得出是否有库存
                int Num_ = Num -actualProdNumInteger;
                //有库存
                if(Num_>0){
                    if((skuNum_ - Num_)<=0){
                        actualNum = skuNum_;
                        traceMdmManifest.setActualProdNum(String.valueOf(skuNum_)+".000");
                    }else{
                        actualNum = Num_;
                        traceMdmManifest.setActualProdNum(String.valueOf(Num_)+".000");
                    }
                }else{
                    traceMdmManifest.setActualProdNum("0.000");
                }
            }
            getSpCreateInListDto.setDnCode(traceMdmManifest.getGyDoNumber());
            getSpCreateInListDto.setItemNo(traceMdmManifest.getItemNo());
            getSpCreateInListDto.setSkuNum(traceMdmManifest.getProdNum());
            getSpCreateInListDto.setSkuNums(traceMdmManifest.getActualProdNum());
            getSpCreateInListDto.setSkuCode(traceMdmManifest.getProdCode());
            getSpCreateInListDto.setSkuName(traceMdmManifest.getProdName());
            getSpCreateInListDto.setId(traceMdmManifest.getId());
            getSpCreateInListDto.setCompleteFlag(traceMdmManifest.getCompleteFlag());
            Integer i1 = actualNum + actualProdNumInteger;
            getSpCreateInListDto.setActualProdNumInteger(i1.toString()+".000");
            GetSpCreateInList.add(getSpCreateInListDto);
        }
        List<GetSpCreateInListDto> GetSpCreateInList_ = GetSpCreateInList.stream().filter(item -> !item.getSkuNums().equals("0.000")).collect(Collectors.toList());
        return GetSpCreateInList_;
    }

}
