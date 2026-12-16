package com.winchannel.traceability.business.util;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.winchannel.traceability.business.mapper.TraceMdmQrCodeMapper;
import com.winchannel.traceability.business.service.TraceMdmQrCodeService;
import com.winchannel.traceability.commons.constant.BusinessCode;
import com.winchannel.traceability.commons.domain.traceability.dto.GetSpCreateInListDto;
import com.winchannel.traceability.commons.domain.traceability.model.TraceMdmQrCode;
import com.winchannel.traceability.commons.domain.traceability.model.TraceTrans;
import lombok.extern.slf4j.Slf4j;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Map;
import java.util.List;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
public class WebServerUtil {



    /**
     * @param todoInfo
     * @return
     */
    public static String getMakeXml(Map<String, Object> todoInfo) {
        StringBuffer sb = new StringBuffer();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<ns0:MT_Delivery_Query_Request_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n" +
                "   <DATA>\n");
        for (String key : todoInfo.keySet()) {
            sb.append("<" + key + ">");
            sb.append(todoInfo.get(key).toString().replaceAll("&", "&amp;"));//特殊字符需要转换
            sb.append("</" + key + ">");
            sb.append("\r\n");
        }
        sb.append("   </DATA>\n" +
                "</ns0:MT_Delivery_Query_Request_RTM_CN>");
        return sb.toString();
    }


    public static String getTransXml(List<TraceTrans> traceTransList) {
        StringBuilder sb = new StringBuilder();
        if (traceTransList != null && traceTransList.size() > 0) {
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<ns0:MT_Trace_Trans_Source_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n");
            for (int i = 0; i < traceTransList.size(); i++) {
                TraceTrans traceTrans = traceTransList.get(i);
                SimpleDateFormat sf = new SimpleDateFormat("yyyyMMddHHmmss");
                String timeStamp = sf.format(traceTrans.getCreatedTime());
                sb.append("     <Line>\n");
                sb.append("         <RowID>" + String.format("%06d", i + 1) + "</RowID>");
                sb.append("\r\n");
                sb.append("         <QRCode>" + traceTrans.getQrCode() + "</QRCode>");
                sb.append("\r\n");
                if ("REL".equalsIgnoreCase(traceTrans.getCustType())){
                    sb.append("         <CustType>" + "RTL" + "</CustType>");
                }else {
                    sb.append("         <CustType>" + traceTrans.getCustType().toUpperCase() + "</CustType>");
                }
                sb.append("\r\n");
                sb.append("         <SAPCustNumber>" + traceTrans.getSapCustno() + "</SAPCustNumber>");
                sb.append("\r\n");
                sb.append("         <TransType>" + traceTrans.getTransType().toUpperCase() + "</TransType>");
                sb.append("\r\n");
                sb.append("         <EndCust>" + traceTrans.getEndCust() + "</EndCust>");
                sb.append("\r\n");
                sb.append("         <TimeStamp>" + timeStamp + "</TimeStamp>");
                sb.append("\r\n");
                sb.append("         <TimeZone>" + "UTC+8" + "</TimeZone>");
                sb.append("\r\n");
                sb.append("     </Line>\n");
            }
            sb.append("</ns0:MT_Trace_Trans_Source_RTM_CN>");
        }
        return sb.toString();
    }





//    public static void main(String[] args) {
//        TraceTrans trans1 = new TraceTrans();
//        trans1.setQrCode("000000000");
//        trans1.setCustType("kkk");
//        trans1.setTransType("bbb");
//        TraceTrans trans2 = new TraceTrans();
//        trans2.setCustType("ccc");
//        trans2.setTransType("www");
//        trans2.setQrCode("hdafjbdjs");
//        List<TraceTrans> traceTransList = new ArrayList<>();
//        traceTransList.add(trans1);
//        traceTransList.add(trans2);
//        WebServerUtil webServerUtil = new WebServerUtil();
//        String transXml = webServerUtil.getTransLinkXml(traceTransList);
//        System.out.println(transXml);
//    }

    /**
     * @param urls
     * @param username
     * @param password
     * @param params
     * @return
     */
    public static JSONObject getWebserver(String urls, String username, String password, String params) {
        long startTime = System.currentTimeMillis();
        log.info("=================getWebserver 开始 Total " + (System.currentTimeMillis() - startTime) + " ms");
        JSONObject rs = new JSONObject();
        URL url = null;
        try {
            url = new URL(urls);
            // 新建链接实例
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setUseCaches(false);
            // 是否打开输入流true|false
            conn.setDoInput(true);
            // 是否打开输出流true|false
            conn.setDoOutput(true);
            // 设置链接超时时间，单位毫秒getDnCodeList
            conn.setConnectTimeout(10000);
            // 设置读取数据超时时间，单位毫秒
            conn.setReadTimeout(10000);
            // Basic Auth：与 Postman/RFC7617 一致，US-ASCII 原样拼接后 Base64（不对密码做 URLEncode/转义）
            // 原 Axis Base64.encode(login.getBytes()) 依赖平台默认字符集，特殊字符密码下可能与 Postman 不一致
            String login = username + ":" + password;
            String encoding = Base64.getEncoder().encodeToString(login.getBytes(StandardCharsets.US_ASCII));
            //设置请求头（先 method 再 header，再写 body）
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "text/xml;charset=UTF-8");
            conn.setRequestProperty("Authorization", "Basic " + encoding);
            log.info("=================getWebserver- Authorization Basic len={}, token={}", encoding.length(), encoding);
            // 获得一个输出流,向服务器写数据,默认情况下,系统不允许向服务器输出内容
            DataOutputStream dos = new DataOutputStream(conn.getOutputStream());// 获得一个输出流,向服务器写数据
            dos.write(params.getBytes("utf-8"));//params就是上面生成的xml内容
            dos.flush();
            //得到响应码
            int responseCode = conn.getResponseCode();
            log.info("=================getWebserver- responseCode 返回状态 " + responseCode);
            if (responseCode == BusinessCode.CODE_200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                String line = null;
                StringBuffer strBuf = new StringBuffer();
                while ((line = reader.readLine()) != null) {
                    strBuf.append(line);
                }
                dos.close();
                reader.close();
                log.info("=================getWebserver- reader.close() 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
                if(StringUtils.isNotBlank(strBuf.toString())){
                    log.info("=================getWebserver-xmltoJson 开始处理");
                    rs = xmltoJson(strBuf.toString());
                }
                rs.put("responseCode", responseCode);
                log.info("=================getWebserver 结束 Total " + (System.currentTimeMillis() - startTime) + " ms");
            } else {
                rs.put("responseCode", responseCode);
                dos.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rs;
    }


    /**
     * 将xml转换为JSON对象
     *
     * @param xml xml字符串
     * @return
     * @throws Exception
     */
    public static JSONObject xmltoJson(String xml) throws Exception {
        JSONObject jsonObject = new JSONObject();
        Document document = DocumentHelper.parseText(xml);
        //获取根节点元素对象
        Element root = document.getRootElement();
        iterateNodes(root, jsonObject);
        return jsonObject;
    }

    /**
     * 遍历元素
     *
     * @param node 元素
     * @param json 将元素遍历完成之后放的JSON对象
     */
    @SuppressWarnings("unchecked")
    public static void iterateNodes(Element node, JSONObject json) {
        //获取当前元素的名称
        String nodeName = node.getName();
        //判断已遍历的JSON中是否已经有了该元素的名称
        if (json.containsKey(nodeName)) {
            //该元素在同级下有多个
            Object Object = json.get(nodeName);
            JSONArray array = null;
            if (Object instanceof JSONArray) {
                array = (JSONArray) Object;
            } else {
                array = new JSONArray();
                array.add(Object);
            }
            //获取该元素下所有子元素
            List<Element> listElement = node.elements();
            if (listElement.isEmpty()) {
                //该元素无子元素，获取元素的值
                String nodeValue = node.getTextTrim();
                array.add(nodeValue);
                json.put(nodeName, array);
                return;
            }
            //有子元素
            JSONObject newJson = new JSONObject();
            //遍历所有子元素
            for (Element e : listElement) {
                //递归
                iterateNodes(e, newJson);
            }
            array.add(newJson);
            json.put(nodeName, array);
            return;
        }
        //该元素同级下第一次遍历
        //获取该元素下所有子元素
        List<Element> listElement = node.elements();
        if (listElement.isEmpty()) {
            //该元素无子元素，获取元素的值
            String nodeValue = node.getTextTrim();
            json.put(nodeName, nodeValue);
            return;
        }
        //有子节点，新建一个JSONObject来存储该节点下子节点的值
        JSONObject object = new JSONObject();
        //遍历所有一级子节点
        for (Element e : listElement) {
            //递归
            iterateNodes(e, object);
        }
        json.put(nodeName, object);
        return;
    }


    /**
     * @param todoInfo
     * @return
     */
    public static String getSpCreateIn(Map<String, Object> todoInfo) {
        StringBuffer sb = new StringBuffer();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<ns0:MT_Goods_Receipt_Request_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n" +
                "   <DATA>\n");
        for (String key : todoInfo.keySet()) {
            sb.append("<" + key + ">");
            sb.append(todoInfo.get(key).toString().replaceAll("&", "&amp;"));//特殊字符需要转换
            sb.append("</" + key + ">");
            sb.append("\r\n");
        }
        sb.append("   </DATA>\n" +
                "</ns0:MT_Goods_Receipt_Request_RTM_CN>");
        return sb.toString();
    }

    public static String getSpCreateInList(List<GetSpCreateInListDto> getSpCreateInListDto) {
        StringBuilder sb = new StringBuilder();
        if (getSpCreateInListDto != null && getSpCreateInListDto.size() > 0) {
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<ns0:MT_Goods_Receipt_Request_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n");
            sb.append("  <DATA>\n");
            sb.append("    <SAP_DO_NO>"+getSpCreateInListDto.get(0).getDnCode()+"</SAP_DO_NO>\n");
            for (int i = 0; i < getSpCreateInListDto.size(); i++) {
                GetSpCreateInListDto getSpCreateInListDto1 = getSpCreateInListDto.get(i);
                sb.append("     <DOLine>\n");
                sb.append("         <ItemNo>" + getSpCreateInListDto1.getItemNo() + "</ItemNo>");
                sb.append("\r\n");
                sb.append("         <SAP_Material>" + getSpCreateInListDto1.getSkuCode() + "</SAP_Material>");
                sb.append("\r\n");
                sb.append("         <SAP_Desc>" +getSpCreateInListDto1.getSkuName() + "</SAP_Desc>");
                sb.append("\r\n");
                sb.append("         <Qty>" + getSpCreateInListDto1.getSkuNums() + "</Qty>");
                sb.append("\r\n");
                sb.append("     </DOLine>\n");
            }
            sb.append("  </DATA>\n");
            sb.append("</ns0:MT_Goods_Receipt_Request_RTM_CN>");
        }
        return sb.toString();
    }

    /**
     * 获取SAP收货请求xml
     * @param getSpCreateInListDto
     * @param transId
     * @return
     */
    public static String getSpCreateInListNew(List<GetSpCreateInListDto> getSpCreateInListDto,Long transId) {
        StringBuilder sb = new StringBuilder();
        if (getSpCreateInListDto != null && getSpCreateInListDto.size() > 0) {
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                    "<ns0:MT_Goods_Receipt_Request_RTM_CN xmlns:ns0=\"http://Goodyear.com/RTM\">\n");
            sb.append("  <DATA>\n");
            sb.append("    <B2B_TRANS_ID>" + ObjectUtil.toString(transId) + "</B2B_TRANS_ID>\n");
            sb.append("    <SAP_DO_NO>"+getSpCreateInListDto.get(0).getDnCode()+"</SAP_DO_NO>\n");
            for (int i = 0; i < getSpCreateInListDto.size(); i++) {
                GetSpCreateInListDto getSpCreateInListDto1 = getSpCreateInListDto.get(i);
                sb.append("     <DOLine>\n");
                sb.append("         <ItemNo>" + getSpCreateInListDto1.getItemNo() + "</ItemNo>");
                sb.append("\r\n");
                sb.append("         <SAP_Material>" + getSpCreateInListDto1.getSkuCode() + "</SAP_Material>");
                sb.append("\r\n");
                sb.append("         <SAP_Desc>" +getSpCreateInListDto1.getSkuName() + "</SAP_Desc>");
                sb.append("\r\n");
                sb.append("         <Qty>" + getSpCreateInListDto1.getSkuNums() + "</Qty>");
                sb.append("\r\n");
                sb.append("     </DOLine>\n");
            }
            sb.append("  </DATA>\n");
            sb.append("</ns0:MT_Goods_Receipt_Request_RTM_CN>");
        }
        return sb.toString();
    }
}
