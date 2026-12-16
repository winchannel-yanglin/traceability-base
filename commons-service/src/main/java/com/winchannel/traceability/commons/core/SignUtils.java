package com.winchannel.traceability.commons.core;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;

/**
 * 接口签名生成规则：
 * 
 * <ol>
 * <li>请求参数排序（包括公共参数和业务参数,除去winc_sign参数和byte[]类型的参数）,根据参数名称的ASCII码表的顺序排序.如：foo=1, bar=2, foo_bar=3,
 * foobar=4排序后的顺序是bar=2, foo=1, foo_bar=3, foobar=4.</li>
 * <li>将排序好的参数名和参数值拼装在一起，根据上面的示例得到的结果为：bar2foo1foo_bar3foobar4.</li>
 * <li>
 * 把拼装好的字符串采用UTF-8编码,使用签名算法对编码后的字节流进行摘要.如果使用MD5算法，则需要在拼装的字符串前后加上clientSecret后, 再进行摘要;
 * 如果使用HMAC_MD5算法,则需要用clientSecret初始化摘要算法后，再进行摘要.</li>
 * <li>将摘要得到的字节流结果使用十六进制表示，如：E349C7D7F5D33CB398C1A0CAEB9C4F7A</li>
 * </ol>
 * 
 * @since  2016-12-5
 * @author WANG YONG TAO
 * 
 */
@Slf4j
public class SignUtils {

  /** UTF-8字符集 **/
  public static final String CHARSET_UTF8 = "UTF-8";
  /** MD5签名方式 */
  public static final String SIGN_METHOD_MD5 = "md5";
  /** HMAC签名方式 */
  public static final String SIGN_METHOD_HMAC = "hmac";

  public static String signWcopRequest(Map<String, String> params, String secret, String signMethod) {

    // 检查参数是否已经排序
    String[] keys = params.keySet().toArray(new String[0]);
    Arrays.sort(keys);

    // 把所有参数名和参数值串在一起
    StringBuilder query = new StringBuilder();
    if (SIGN_METHOD_MD5.equals(signMethod)) {
      query.append(secret);
    }

    String noSignParams = params.get("no_sign_params");
    outter: for (String key : keys) {
        if ("winc_sign".equals(key) || "no_sign_params".equals(key)) continue;
        if (StringUtils.isNotBlank(noSignParams)) {
            String[] ps = noSignParams.trim().split(",");
            for (String p : ps) {
                if (p.equals(key)) continue outter;
            }
        }
        String value = params.get(key);
        if (StringUtils.isNotBlank(key) && StringUtils.isNotBlank(value)) {
            query.append(key).append(value);
        }
    }

    // 使用MD5/HMAC加密
    byte[] bytes = new byte[0];
    if (SIGN_METHOD_HMAC.equals(signMethod)) {
      bytes = encryptHMAC(query.toString(), secret);
    } else {
      query.append(secret);
      try {
        bytes = encryptMD5(query.toString());
      } catch (Exception e) {
        log.error(e.getMessage(), e);
      }
    }
    return byte2hex(bytes);
  }

  public static byte[] encryptHMAC(String data, String secret){
    byte[] bytes = new byte[0];
    try {
      // 用clientSecret初始化摘要算法
      SecretKey secretKey = new SecretKeySpec(secret.getBytes(CHARSET_UTF8), "HmacMD5");
      Mac mac = Mac.getInstance(secretKey.getAlgorithm());
      mac.init(secretKey);
      bytes = mac.doFinal(data.getBytes(CHARSET_UTF8));
    }catch (Exception e) {
      log.error(e.getMessage(), e);
    }
    return bytes;
  }

  public static byte[] encryptMD5(String data) {
    byte[] bytes = new byte[0];
    try {
      bytes = encryptMD5(data.getBytes(CHARSET_UTF8));
    } catch (Exception e) {
      log.error(e.getMessage(), e);
    }
    return bytes;
  }

  public static byte[] encryptMD5(byte[] data) {
    MessageDigest md5 = null;
    try {
      md5 = MessageDigest.getInstance("MD5");
      md5.update(data);
    } catch (NoSuchAlgorithmException e) {
      log.error(e.getMessage(), e);
    }
    byte[] md5Digest = new byte[0];
    if (md5 != null) {
      md5Digest = md5.digest();
    }
    return md5Digest;
  }

  /**
   * 把二进制转化为大写的十六进制.
   * 
   * @param bytes
   * @return
   */
  public static String byte2hex(byte[] bytes) {
    StringBuilder sign = new StringBuilder();
    for (int i = 0; i < bytes.length; i++) {
      String hex = Integer.toHexString(bytes[i] & 0xFF);
      if (hex.length() == 1) {
        sign.append("0");
      }
      sign.append(hex.toUpperCase());
    }
    return sign.toString();
  }

}
