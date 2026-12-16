package net.business;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.winchannel.traceability.business.exception.BusinessException;
import com.winchannel.traceability.business.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import net.constant.ConfigConstant;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zwq
 * @description 地址相关
 * @date 2024/08/14
 */
@Slf4j
public class AddressWy {


    /**
     * 获取地址经纬度
     */
    @Test
    public void obtainGpsLatAndGpsLonByAddress2(){
        String realAddress = "山东省济南市槐荫区匡山街道新沙工业园新沙一街18号";
        Map<String,String> result = new HashMap<>(2);
        try {
            RestTemplate restTemplate = new RestTemplate();
            String forObject = restTemplate.getForObject("https://restapi.amap.com/v5/place/text?key=8aeb64cc1f63f98668ef31033a5fa8fc&keywords=" + realAddress, String.class);
            Map<String, Object> mapTypes = JSON.parseObject(forObject);
            if(mapTypes.get("status").equals("1")){
                JSONObject pois = ((JSONObject) mapTypes).getJSONArray("pois").getJSONObject(0);
                log.info(pois.getString("location"));
                result.put("gpsLon",pois.getString("location").split(",")[0]);
                result.put("gpsLat",pois.getString("location").split(",")[1]);
                System.out.println("result："+ JsonUtil.toJSONString(result));
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test
    public void sqlConcatTest(){
        String  goodyearInnovative = "";
        List<String> goodyearPerformanceList1= Arrays.asList(goodyearInnovative.split(","));
        Map<String, Object> sqlParams = new HashMap<String, Object>();
        sqlParams.put("goodyearPerformanceList",goodyearPerformanceList1);
        StringBuilder performanceSql = new StringBuilder();
        //TODO 性能表现
        if(sqlParams.get("goodyearPerformanceList") != null){
            List<String> goodyearPerformanceList = (List<String>) sqlParams.get("goodyearPerformanceList");
            performanceSql.append("AND (");
            for(String goodyearPerformance : goodyearPerformanceList){
                performanceSql.append(" CHARINDEX('"+goodyearPerformance+"',t2.GOODYEAR_PERFORMANCE)>0 OR");
            }
            performanceSql = new StringBuilder(performanceSql.substring(0, performanceSql.length() - 3)+")");

        }
        System.out.println(performanceSql.toString());
    }


}
