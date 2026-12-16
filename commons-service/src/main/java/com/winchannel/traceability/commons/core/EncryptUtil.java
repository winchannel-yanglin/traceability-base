package com.winchannel.traceability.commons.core;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.IOUtils;

/**
 * 
 * @author mahongliang
 * @date  2018年1月24日 下午9:25:14
 * @Description 加密
 * @version
 */
public class EncryptUtil {
	
	private EncryptUtil(){}

    /**
     *
     * @author chenjingsheng
     * @date  2021年04月15日 下午8:44:29
     * @Description 加密
     * @param jsonStr
     * @param key
     * @param key1
     * @return
     */
    public static byte[] encrypt(String jsonStr,String key,String key1) {

        byte[] infoB = new byte[0];
        try {
            infoB = JSONDateZip.zip(jsonStr.getBytes("UTF-8"));
            infoB = AESTool.encrypt(infoB, KeysUtil.key(key,key1));
        } catch (UnsupportedEncodingException e1) {
            e1.printStackTrace();
        }
        return infoB;
    }

	/**
	 * 
	 * @author mahongliang
	 * @date  2018年1月24日 下午9:25:29
	 * @Description 加密
	 * @param jsonStr
	 * @return
	 */
	public static byte[] encrypt(String jsonStr) {

		byte[] infoB = new byte[0];
		try {
			infoB = JSONDateZip.zip(jsonStr.getBytes("UTF-8"));
			infoB = AESTool.encrypt(infoB, KeysUtil.key());
		} catch (UnsupportedEncodingException e1) {
			e1.printStackTrace();
		}
		return infoB;
	}

    /**
     * 加密
     * @param responseBody
     * @return
     */
	public static final byte[] encrypt(byte[] responseBody){
        byte[] zip = JSONDateZip.zip(responseBody);
        return AESTool.encrypt(zip, KeysUtil.key());
    }

	/**
	 * 
	 * @author mahongliang
	 * @date  2018年1月24日 下午9:29:52
	 * @Description 文件加密
	 * @param list	文件名集合
	 * @return
	 */
    public static Map<String, byte[]> encryptFile(List<String> list) {
        Map<String, byte[]> map = new HashMap<String, byte[]>();
        for (int i = 0; i < list.size(); i++) {
            map.put(new File(list.get(i)).getName(), encryptF(new File(list.get(i))));
        }
        return map;
    }


    public static byte[] encryptF(File file) {
        InputStream input = null;
        ByteArrayOutputStream out = null;
        try {
            input = new FileInputStream(file);
            out = new ByteArrayOutputStream();
            IOUtils.copy(input, out);
            out.flush();
            out.close();
            input.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            IOUtils.closeQuietly(input);
            IOUtils.closeQuietly(out);
        }
        byte[] infoB = null;
        try {
            infoB = AESTool.encrypt(out.toByteArray(), KeysUtil.key());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return infoB;
    }


    public static byte[] intToBinary(int src) {
        int length = 4;
        byte[] byts = new byte[length];
        for (int i = 0; i < length; i++) {
            byts[i] = (byte) ((src >>> ((length - 1 - i) * 8)) & 0xFF);
        }
        return byts;
    }


    public static byte[] intToBinaryForTwo(int src) {
        int length = 2;
        byte[] byts = new byte[length];
        for (int i = 0; i < length; i++) {
            byts[i] = (byte) ((src >>> ((length - 1 - i) * 8)) & 0xFF);
        }
        return byts;
    }


    public static File writeFile(byte[] data, File file) {
        DataOutputStream out = null;
        FileOutputStream fout = null;
        BufferedOutputStream bout = null;
        byte[] m_datapadding = {0x00};
        try {
            fout = new FileOutputStream(file);
            bout = new BufferedOutputStream(fout);
            out = new DataOutputStream(bout);
            out.write(data);
            out.write(m_datapadding);
            out.flush();
            fout.flush();
            bout.flush();
            out.close();
            bout.close();
            fout.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            IOUtils.closeQuietly(out);
            IOUtils.closeQuietly(fout);
            IOUtils.closeQuietly(bout);
        }
        return file;
    }


}
