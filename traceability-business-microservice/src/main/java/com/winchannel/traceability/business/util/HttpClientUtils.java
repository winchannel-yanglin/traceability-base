package com.winchannel.traceability.business.util;



import org.apache.commons.codec.binary.Base64;
import com.alibaba.fastjson.JSONObject;
import com.winchannel.traceability.commons.core.DecryptUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;

import java.io.IOException;

/**
 * 使用
 *
 * @author liangwenbo
 */
@SuppressWarnings({"resource", "deprecation"})
public class HttpClientUtils {


    public static JSONObject doGet(String url, String params) throws ClientProtocolException, IOException {
        JSONObject jsonObject = new JSONObject();
        HttpClient httpClient = new DefaultHttpClient();
        HttpGet httpGet = new HttpGet(url);
        HttpResponse httpResponse = httpClient.execute(httpGet);
        if (httpResponse.getStatusLine().getStatusCode() == 200) {
            // 请求和响应都成功了
            HttpEntity entity = httpResponse.getEntity();// 调用getEntity()方法获取到一个HttpEntity实例
            String response =  EntityUtils.toString(entity, "utf-8");// 用EntityUtils.toString()这个静态方法将HttpEntity转换成字符串,防止
            jsonObject =JSONObject.parseObject(response);
        }
        return jsonObject;
    }

    /**
     * localhost：8091/message
     *
     * @param url    http:localhost：8080
     * @return params 参数
     * @throws ClientProtocolException
     * @throws IOException
     */
    public static JSONObject doPost(String url, String params) throws Exception {
        HttpClient httpClient = new DefaultHttpClient();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
        if (StringUtils.isNotBlank(params)) {
            httpPost.setEntity(new StringEntity(params, "utf-8"));
        }
        HttpResponse httpResponse = httpClient.execute(httpPost);
        // 请求和响应都成功了
        HttpEntity entity = httpResponse.getEntity();// 调用getEntity()方法获取到一个HttpEntity实例
        String response  = EntityUtils.toString(entity, "utf-8");// 用EntityUtils.toString()这个静态方法将HttpEntity转换成字符串,防止
        JSONObject jsonObject =JSONObject.parseObject(response);
        return jsonObject;
    }
}
