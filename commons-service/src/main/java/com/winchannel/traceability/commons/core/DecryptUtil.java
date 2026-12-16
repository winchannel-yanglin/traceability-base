package com.winchannel.traceability.commons.core;

import java.io.UnsupportedEncodingException;
import java.util.Base64;

/**
 * @author mahongliang
 * @date 2018年1月24日 下午9:18:53
 * @Description 解密
 */
public class DecryptUtil {

    private DecryptUtil() {
    }

    /**
     *
     * @author chenjingsheng
     * @date  2021年04月15日 下午8:44:29
     * @Description 加密
     * @param info
     * @param key
     * @param key1
     * @return
     */
    public static String decipher(String info,String key,String key1) {
        byte[] deinfo = Base64.getDecoder().decode(info);
        byte[] infoB = AESTool.decrypt(deinfo, KeysUtil.key(key,key1));
        String deComPressInfo = null;
        try {
            deComPressInfo = new String(JSONDateZip.unzip(infoB), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return deComPressInfo;
    }

    /**
     * @param info
     * @return
     * @author mahongliang
     * @date 2018年1月24日 下午9:19:10
     * @Description 解密
     */
    public static String decipher(String info) {
        byte[] deinfo = Base64Utils.decode(info);
        byte[] infoB = AESTool.decrypt(deinfo, KeysUtil.key());
        String deComPressInfo = null;
        try {
            deComPressInfo = new String(JSONDateZip.unzip(infoB), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return deComPressInfo;
    }

    /**
     * 解密
     * @param requestBody
     * @return
     */
    public static final byte[] decipher(byte[] requestBody) {
        byte[] infoB = AESTool.decrypt(requestBody, KeysUtil.key());
        return JSONDateZip.unzip(infoB);
    }
}
