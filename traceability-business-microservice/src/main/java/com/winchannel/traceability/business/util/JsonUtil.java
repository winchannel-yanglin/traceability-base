package com.winchannel.traceability.business.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

public class JsonUtil {

    private static final ObjectMapper mapper = new ObjectMapper();
    
    public static final String DATA = "data";

    static {
        mapper.getSerializerProvider().setNullValueSerializer(new JsonSerializer<Object>() {

            @Override
            public void serialize(Object arg0, JsonGenerator arg1, SerializerProvider arg2) throws IOException, JsonProcessingException {
                arg1.writeString("");
            }

        });
        // 写死成中国时区
        TimeZone china = TimeZone.getTimeZone("GMT+08:00");
        mapper.setTimeZone(china);
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * @param value
     * @return
     * @author 魏冰
     * @date 2017年4月15日 下午8:12:42
     * @Description 任意Java对象转换成json字符串
     * @version 1.0
     */
    public static String toJSONString(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析json字符串为对象,失败时,返回null
     *
     * @param content
     * @param clazz
     * @param <T>
     * @return
     */
    public static <T> T tryParseJSONObject(String content, Class<T> clazz) {
        try {
            return mapper.readValue(content, clazz);
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * @param content
     * @param clazz
     * @return
     * @author 魏冰
     * @date 2017年4月15日 下午8:13:06
     * @Description 解析json对象字符串
     * @version 1.0
     */
    public static <T> T parseJSONObject(String content, Class<T> clazz) {
        try {
            return mapper.readValue(content, clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param content
     * @param typeReference 自定义map泛型
     * @return
     * @author 魏冰
     * @date 2017年4月15日 下午8:34:07
     * @Description 解析json对象字符串
     * @version 1.0
     */
    public static <T> T parseJSONObject(String content, TypeReference<T> typeReference) {
        try {
            return mapper.readValue(content, typeReference);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param content
     * @return
     * @author 魏冰
     * @date 2017年4月15日 下午8:34:07
     * @Description 解析json对象字符串，返回固定类型Map
     * @version 1.0
     */
    public static Map<String, Object> parseJSONObject(String content) {
        try {
            return mapper.readValue(content, new TypeReference<Map<String, Object>>() {
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param content
     * @param entityClass
     * @return
     * @author 魏冰
     * @date 2017年4月15日 下午8:13:29
     * @Description 解析json数组字符串
     * @version 1.0
     */
    public static <T> List<T> parseJSONArray(String content, Class<T> entityClass) {
        JavaType javaType = getCollectionType(List.class, entityClass);
        try {
            return mapper.readValue(content, javaType);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 转换为json对象, 失败时返回null
     *
     * @param content
     * @return 转换失败返回null
     */
    public static JsonNode tryParseJson(String content) {
        if (StringUtils.isBlank(content)) {
            return null;
        }
        try {
            return mapper.readTree(content);
        } catch (IOException e) {
            return null;
        }
    }
    
    
    public static final <T> List<T> parseArray(String text, Class<T> clazz) {
		if(text == null){
			return null;
		}
		
		JSONObject jsonObject = JSON.parseObject(text);
		JSONArray data = jsonObject.getJSONArray(DATA);
		if(data == null){
			return null;
		}
		
		return JSON.parseArray(data.toJSONString(), clazz);
    } 

    private static JavaType getCollectionType(Class<?> collectionClass, Class<?> entityClass) {
        return mapper.getTypeFactory().constructParametricType(collectionClass, new Class[]{entityClass});
    }

    public static ObjectNode createObjectNode() {
        return mapper.createObjectNode();
    }

    public static ArrayNode createArrayNode() {
        return mapper.createArrayNode();
    }

    /**
     * 生成随机字符串
     * @return
     */
    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }
}
