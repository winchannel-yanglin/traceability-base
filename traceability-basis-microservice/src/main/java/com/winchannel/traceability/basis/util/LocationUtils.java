package com.winchannel.traceability.basis.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.winchannel.traceability.commons.util.JsonUtil;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.util.*;

/**
 * @author dingyanqing
 * @site
 * @company
 * @create 2022-11-17 14:30
 */
public class LocationUtils {
    private static final Logger log = LoggerFactory.getLogger(LocationUtils.class);
    private static Random random = new Random();
    private static String mapApiHost = "https://restapi.amap.com/v3/geocode/geo";
    private static String mapApikey;
    private static int keyNum = 0;

    public static List<String> keyList = new ArrayList<String>();
    static{
        keyList.add("5a6dc30f611f9b9743d4f3537d6a032b");
        keyList.add("e58c2a1b5433172981dc8e157d03c6b0");
        keyList.add("cef34da6e35a37b2a1bc713b2df1fd89");
        keyList.add("ab9506837a28451992f43420d505b3ee");
        keyList.add("b522cfcea3f773b8b6b86342dd3188a6");

        mapApikey = keyList.get(keyNum);
    }
    /**
     *
     * @param realAddress
     * @return
     *  map :gpsLon ->经度 ； gpsLat ->维度
     */
    public static Map<String,String> obtainGpsLatAndGpsLonByAddress(String realAddress){
        Map<String,String> result = new HashMap<>(2);
        try {
            mapApikey = keyList.get(random.nextInt(keyList.size()));
            String address = URLEncoder.encode(realAddress, "UTF-8");
            String url = mapApiHost + "?address=" + address + "&output=JSON" + "&key=" + mapApikey;
            Integer timeOutMsInt = 5000; // 默认5s
            CloseableHttpClient httpclient = HttpHelper.createHttpClient(timeOutMsInt);
            String resultStr = HttpHelper.executeGet(httpclient, url, "", "", "UTF-8", false);
            if (resultStr!= null) {
                JSONObject geocodesObject = JSONObject.parseObject(resultStr);
                Object geocodesJson = geocodesObject.get("geocodes");
                String geocodesStr = JSONObject.toJSONString(geocodesJson);
                JSONArray geocodesArrays = JSONObject.parseArray(geocodesStr);
                if (geocodesArrays != null && geocodesArrays.size() != 0) {
                    for (Object geocodesArray : geocodesArrays) {
                        JSONObject locationObject = (JSONObject) geocodesArray;
                        Object locationJson = locationObject.get("location");
                        String location = JSONObject.toJSONString(locationJson);
                        String[] locationList = location.split(",");
                        String longItude = locationList[0].replace("\"", "");
                        String latItude = locationList[1].replace("\"", "");
                        log.info("longItude:" + longItude + "----------" + "latItude" + latItude);
                        result.put("gpsLon",longItude);
                        result.put("gpsLat",latItude);
                        /*Object formattedAddressJson = locationObject.get("formatted_address");
                        String formattedAddress = JSONObject.toJSONString(formattedAddressJson).replace("\"", "");
                        Object countryJson = locationObject.get("country");
                        String country = JSONObject.toJSONString(countryJson).replace("\"", "");
                        Object provinceJson = locationObject.get("province");
                        String province = JSONObject.toJSONString(provinceJson).replace("\"", "");
                        Object cityCodeJson = locationObject.get("citycode");
                        String cityCode = JSONObject.toJSONString(cityCodeJson).replace("\"", "");
                        Object cityJson = locationObject.get("city");
                        String city = JSONObject.toJSONString(cityJson).replace("\"", "");
                        Object districtJson = locationObject.get("district");
                        String district = JSONObject.toJSONString(districtJson).replace("\"", "");
                        log.info("formatted_address=" + formattedAddress + "---" + "country=" + country + "---" + "province=" + province + "---" + "citycode=" + cityCode + "---" + "city=" + city + "---" + "district=" + district);
                        */
                        return result;
                    }
                }
            }else{
                return  null;
            }
        }catch (Exception e){
            return  null;
        }
            return  null;
        }


    /**
     *
     * @param realAddress
     * @return
     *  map :gpsLon ->经度 ； gpsLat ->维度
     */
    public static Map<String,String> obtainGpsLatAndGpsLonByAddress2(String realAddress){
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
                return result;
            }else{
                return  null;
            }
        }catch (Exception e){
            return  null;
        }
    }

    /**
     * 根据地址查询经纬度
     * @param args
     */
    public static void main(String[] args) {
        Map<String,String> result = new HashMap<>(2);
        try {
            String realAddress = "河北省邯郸市建设大街96号";
            RestTemplate restTemplate = new RestTemplate();
            String forObject = restTemplate.getForObject("https://restapi.amap.com/v5/place/text?key=8aeb64cc1f63f98668ef31033a5fa8fc&keywords=" + realAddress, String.class);
            Map<String, Object> mapTypes = JSON.parseObject(forObject);
            if(mapTypes.get("status").equals("1")){
                JSONObject pois = ((JSONObject) mapTypes).getJSONArray("pois").getJSONObject(0);
                log.info(pois.getString("location"));
                result.put("gpsLon",pois.getString("location").split(",")[0]);
                result.put("gpsLat",pois.getString("location").split(",")[1]);
                System.out.println(JsonUtil.toJSONString(result));
            }
        }catch (Exception e){
            log.info("根据地址查询经纬度异常，msg:{}",e.getMessage());
        }
    }

}
