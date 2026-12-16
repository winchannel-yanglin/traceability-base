package com.winchannel.traceability.business.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.util.StringUtil;
import com.winchannel.traceability.commons.constant.Constant;
import com.winchannel.traceability.commons.domain.user.model.CustomerInfo;
import com.winchannel.traceability.commons.domain.user.model.User;
import com.winchannel.traceability.commons.domain.user.vo.UserUtilVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @author liuhaowen
 * @Title:
 * @Package
 * @Description:
 * @date 2021/5/813:58
 */
@Component
public class UserUtil {
    private static Logger logger = LoggerFactory.getLogger(UserUtil.class);
    private static StringRedisTemplate stringRedisTemplate;
    @Autowired
    public void setRedisTemplate(StringRedisTemplate stringRedisTemplate){
        UserUtil.stringRedisTemplate = stringRedisTemplate;
    }


    public static UserUtilVo getUserData() throws JsonProcessingException {
        HttpServletRequest request = getRequest();
        if(request!=null){
            String token = getRequest().getHeader("token");// 从 http 请求头中取出 token
            String userCode = stringRedisTemplate.opsForValue().get(Constant.USER_TOKEN + token);
            String userData = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + userCode);
            if(!StringUtil.isEmpty(userData)){
                UserUtilVo userRet= new UserUtilVo();
                Map<String, Object> mapTypes = JSON.parseObject(userData);
                ObjectMapper objectMapper = new ObjectMapper();
                String jsonInfo = objectMapper.writeValueAsString(mapTypes.get("user"));
                String jsonInfoCom = objectMapper.writeValueAsString(mapTypes.get("customer"));
                JSONArray userDataPermission = ((JSONObject) mapTypes).getJSONArray("userDataPermission");
                List<String> userDataPermissionStrings = JSONObject.parseArray(userDataPermission.toJSONString(), String.class);
                User user= objectMapper.readValue(jsonInfo, User.class);
                CustomerInfo customerInfo= objectMapper.readValue(jsonInfoCom, CustomerInfo.class);
                userRet.setUser(user);
                userRet.setCustomerInfo(customerInfo);
                userRet.setToken(token);
                userRet.setUserDataPermission(userDataPermissionStrings);
                return userRet;
            }
        }
        return null;
    }
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return requestAttributes == null ? null : requestAttributes.getRequest();
    }


    public static UserUtilVo getCurrentUserData() {
        String token = getRequest().getHeader("token");// 从 http 请求头中取出 token
        String userCode = stringRedisTemplate.opsForValue().get(Constant.USER_TOKEN + token);
        String userData = stringRedisTemplate.opsForValue().get(Constant.USER_CODE + userCode);
        UserUtilVo userRet = null;
        try {
            if(!StringUtil.isEmpty(userData)){
                userRet= new UserUtilVo();
                Map<String, Object> mapTypes = JSON.parseObject(userData);
                ObjectMapper objectMapper = new ObjectMapper();
                String jsonInfo = objectMapper.writeValueAsString(mapTypes.get("user"));
                String jsonInfoCom = objectMapper.writeValueAsString(mapTypes.get("customer"));
                JSONArray userDataPermission = ((JSONObject) mapTypes).getJSONArray("userDataPermission");
                List<String> userDataPermissionStrings = JSONObject.parseArray(userDataPermission.toJSONString(), String.class);
                User user= objectMapper.readValue(jsonInfo, User.class);
                CustomerInfo customerInfo= objectMapper.readValue(jsonInfoCom, CustomerInfo.class);
                userRet.setUser(user);
                userRet.setCustomerInfo(customerInfo);
                userRet.setToken(token);
                userRet.setUserDataPermission(userDataPermissionStrings);

            }
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            logger.error("getCurrentUserData error :{}",e);
        }
        if (userRet == null) {
            logger.error("getCurrentUserData is null :{}",userRet);
            throw new RuntimeException("用户获取异常");
        }
        return userRet;
    }

}
