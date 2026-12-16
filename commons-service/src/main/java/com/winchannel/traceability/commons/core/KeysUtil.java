package com.winchannel.traceability.commons.core;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author mahongliang
 * @date  2018年1月24日 下午9:18:20
 * @Description 加解密key
 * @version
 */
public class KeysUtil {
	public static final String key = "7238799724734f41992b3890d575bb1d";
	
	public static final String key1 = "8F, Block E, Dazhongsi Zhongkun Plaza, No. A18 West Beisanhuan Road, Haidian District, Beijing";
	
	private KeysUtil(){}

	/**
	 *
	 * @author chenjingsheng
	 * @date  2021年04月15日 下午8:44:29
	 * @param str 加密字符串
	 * @param str1 加密字符串1
	 * @Description 加解密key
	 * @return
	 */
	public static byte[] key(String str,String str1) {
		byte[] kByte1 = MD5Tool.getMD5Str(str1);
		byte[] kByte2 = MD5Tool.getMD5Str(str);
		List<byte[]> byteList = new ArrayList<byte[]>();
		byteList.add(kByte1);
		byteList.add(kByte2);
		return ByteUtil.sysCopy(byteList);
	}

	/**
	 * 
	 * @author mahongliang
	 * @date  2018年1月24日 下午9:17:03
	 * @Description 加解密key
	 * @return
	 */
	public static byte[] key() {
        byte[] kByte1 = MD5Tool.getMD5Str(KeysUtil.key1);
        byte[] kByte2 = MD5Tool.getMD5Str(KeysUtil.key);
        List<byte[]> byteList = new ArrayList<byte[]>();
        byteList.add(kByte1);
        byteList.add(kByte2);
        return ByteUtil.sysCopy(byteList);
    }

//	/**
//	 * 生成32位字节码密钥文件
//	 * @param args
//	 * @throws IOException
//	 */
//	public static void main(String[] args) throws IOException {
//		File file = new File ("D:\\sec.zip");
//		FileOutputStream fos = new FileOutputStream(file);
//		InputStream is = new ByteArrayInputStream(key());
//		int len=0;
//		byte[] buff = new byte[1024];
//		while((len=is.read(buff))!=-1) {
//			fos.write(buff,0, len);
//		}
//		is.close();
//		fos.close();
//	}
	
}
