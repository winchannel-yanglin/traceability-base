package com.winchannel.traceability.commons.core;

import java.io.UnsupportedEncodingException;

public class EncryptAspectUtil {
	
	private EncryptAspectUtil(){}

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
}
