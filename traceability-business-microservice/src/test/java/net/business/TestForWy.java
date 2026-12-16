package net.business;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONObject;
import com.winchannel.traceability.business.exception.BusinessException;
import com.winchannel.traceability.business.util.JsonUtil;
import com.winchannel.traceability.commons.util.MD5Util;
import lombok.extern.slf4j.Slf4j;
import net.constant.ConfigConstant;
import org.joda.time.LocalDateTime;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * @author zwq
 * @description SAP接口调试
 * @date 2024/08/14
 */
@Slf4j
public class TestForWy {


    /**
     * 通知外运退货
     */
    @Test
    public void tailUrlUpdateOrder(){
        JSONObject JSON = new JSONObject();
        JSON.put("tonken",this.getTailToken());
        JSON.put("status","RET");
        JSON.put("orderno","T2260041528813963674 ");

        Map<String,Object> param = new HashMap<>();
        param.put("service", "restServiceNew");
        param.put("method", "executeProcedureNew");
        param.put("procedureName", "wmwhse50.long_tail_edi_pkg.orderstusset");
        param.put("params",JSON.toJSONString());

        log.info("请求参数：{}",param);
        HttpResponse execute = HttpRequest.post(ConfigConstant.tailUrlIp + ConfigConstant.tailUrlUpdateOrder)
                .contentType("application/x-www-form-urlencoded").form(param).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("响应参数：{}",jsonObject);
    }

    /**
     * 批量更新通知外运退货
     */
    @Test
    public void batchTailUrlUpdateOrder(){
        List<String> list = Arrays.asList("T2262249912105724154",
                "T2282171449504533254",
                "T4046443704597510328",
                "T4080475872186071424",
                "T4082498173173697738",
                "T4109613591076706247",
                "T2355228553537520677",
                "T2254445187043515670");
        for(String orderNo:list){
            this.updateWyOrderStatus(orderNo);
        }
    }

    /**
     * 获取token
     * @return
     */
    public String getTailToken(){
        JSONObject JSON = new JSONObject();
        JSON.put("userid",ConfigConstant.userid);
        JSON.put("pwd",ConfigConstant.pwd);
        Map<String,Object> param = new HashMap<>();
        param.put("service", "restServiceNew");
        param.put("method", "newLogin");
        param.put("params",JSON.toJSONString());

//        log.info("请求参数：{}",param);
        HttpResponse execute = HttpRequest.post(ConfigConstant.tailUrlIp + ConfigConstant.token)
                .contentType("application/x-www-form-urlencoded").form(param).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
//        log.info("响应参数：{}",jsonObject);
        if (!StringUtils.isEmpty(jsonObject) && jsonObject.get("flag").equals("1")){
            return jsonObject.get("tonken").toString();
        }else {
//            log.info("获取token失败");
            throw new BusinessException(5001,"获取长尾token失败。");
        }
    }

    /**
     * 更新外运订单状态
     * @param orderNo
     */
    public void updateWyOrderStatus(String orderNo){
        JSONObject JSON = new JSONObject();
        JSON.put("tonken",this.getTailToken());
        JSON.put("status","RET");
        JSON.put("orderno",orderNo);

        Map<String,Object> param = new HashMap<>();
        param.put("service", "restServiceNew");
        param.put("method", "executeProcedureNew");
        param.put("procedureName", "wmwhse50.long_tail_edi_pkg.orderstusset");
        param.put("params",JSON.toJSONString());

        log.info("请求参数：{}",param);
        HttpResponse execute = HttpRequest.post(ConfigConstant.tailUrlIp + ConfigConstant.tailUrlUpdateOrder)
                .contentType("application/x-www-form-urlencoded").form(param).execute();
        JSONObject jsonObject = JSONObject.parseObject(execute.body());
        log.info("响应参数：{}",jsonObject);
    }

    @Test
    public void dateConvert() throws ParseException {
        String md5Str = MD5Util.getMD5Str("cDcWmibTirsJYTxdtZXNYl" + "ymAuldujAN");
        System.out.println(md5Str);
        String md5StrSubstring = md5Str.substring(0, 6).toUpperCase(Locale.ROOT);
        System.out.println(md5StrSubstring);
        Map<String, String> md5StrMap = new HashMap();
        md5StrMap.put("371CF8","cDcWmibTirsJYTxdtZXNYl");
        md5StrMap.put("45ED15","cDcWmibTirsJYTxdtZXNYl");
        md5StrMap.put("371CF8","cDcWmibTirsJYTxdtZXNYl");
        md5StrMap.put("371CF8","6666");
        System.out.println(JsonUtil.toJSONString(md5StrMap));
    }


    @Test
    public void convertToDate() throws ParseException {
        /*String effective_time= "";
        String expiration_time= "";
        String startDate = "2025-12-01";
        String endDate = "2025-4-01";
        String endDate11 = "2025-4-2";
        String endDate22 = "2025-4-01";

        //日期格式校验
        if(org.apache.commons.lang3.StringUtils.isNotBlank(startDate) && !isValidDate1(startDate.trim())){
            log.info("第" + 1 + "行(包含表头)：生效日期格式不正确，正确格式为【yyyy/MM/dd HH:mm】或【yyyy-MM-dd HH:mm】");
        }
        if(org.apache.commons.lang3.StringUtils.isNotBlank(endDate) && !isValidDate1(endDate.trim())){
            log.info("第" + 1 + "行(包含表头)：失效日期格式不正确，正确格式为【yyyy/MM/dd HH:mm】或【yyyy-MM-dd HH:mm】");
        }
        if( org.apache.commons.lang3.StringUtils.isNotBlank(endDate11) && !isValidDate1(endDate11.trim())){
            log.info("第" + 1 + "行(包含表头)：失效日期格式不正确，正确格式为【yyyy/MM/dd HH:mm】或【yyyy-MM-dd HH:mm】");
        }
        if(org.apache.commons.lang3.StringUtils.isNotBlank(endDate22) && !isValidDate1(endDate22.trim())){
            log.info("第" + 1 + "行(包含表头)：失效日期格式不正确，正确格式为【yyyy/MM/dd HH:mm】或【yyyy-MM-dd HH:mm】");
        }

        //格式转换
        try {
            startDate = dateFormat(startDate.trim());
            endDate = dateFormat(endDate.trim());
        } catch (ParseException e) {
            log.info("第" + 1 + "行(包含表头)：失效日期或失效日期格式不正确，正确格式为【yyyy/MM/dd HH:mm】");
        }

        log.info("startDate New value >>>> " + startDate);
        log.info("endDate New value >>>> " + endDate);

        effective_time = startDate+" 00:00:00";
        expiration_time = endDate+" 23:59:59";

        SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date startDate1 = dateFormatter.parse(effective_time);
            Date endDate1 = dateFormatter.parse(expiration_time);
            org.joda.time.LocalDateTime startTime = org.joda.time.LocalDateTime.fromDateFields(startDate1);
            org.joda.time.LocalDateTime endTime = LocalDateTime.fromDateFields(endDate1);
            int comparison = startTime.compareTo(endTime);
            log.info("effective_time New value >>>> " + dateFormatter.format(startDate1));
            log.info("expiration_time New value >>>> " + dateFormatter.format(endDate1));
            if(comparison >= 0) {
                log.error("行" +1 + "行(包含表头)： 生效时间必须小于失效时间");
                return;
            }
        } catch (Exception e) {
            return;
        }*/


    }

    public String dateFormat(String dateStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat newSdf = new SimpleDateFormat("M/d/yy");
        if(dateStr.contains("/")){
            dateStr = sdf.format(newSdf.parse(dateStr));
        }else{
            dateStr = sdf.format(sdf.parse(dateStr));
        }
        return dateStr;
    }


    public boolean isValidDate(String dateStr) {
        DateTimeFormatter formatter =DateTimeFormatter.ofPattern("yyyy/MM/dd");
        try {
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public boolean isValidDate1(String dateStr) {
        DateTimeFormatter formatter =DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }



}
