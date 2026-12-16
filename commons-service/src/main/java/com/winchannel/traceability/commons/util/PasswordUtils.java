package com.winchannel.traceability.commons.util;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.StandardPasswordEncoder;

/**
 * 密码加密与验证工具类，使用SHA-256加密，产生长度为80的加密串，随机盐，每次产生的加密串不同
 * 
 * @author IceWee
 */
public class PasswordUtils {

	private static final String ENCODE_SECRET = "SHA-256";
	private static final PasswordEncoder encoder = new StandardPasswordEncoder(ENCODE_SECRET);

	/**
	 * 密码加密
	 * 
	 * @param rawPassword 未加密密码
	 * @return
	 */
	public static String encrypt(String rawPassword) {
		return encoder.encode(rawPassword);
	}

	/**
	 * 密码验证
	 * 
	 * @param rawPassword 未加密密码
	 * @param encodedPassword 已加密密码
	 * @return
	 */
	public static boolean match(String rawPassword, String encodedPassword) {
		return encoder.matches(rawPassword, encodedPassword);
	}

	 public static void main(String[] args) {
	 String rawPassword = "goodyear1234567";
	 String encrypt = encrypt(rawPassword);
	 System.out.println(encrypt);
	 System.out.println(match(rawPassword, encrypt));
	 System.out.println("-------------------------");
	 String encrypt2 = encrypt(rawPassword);
	 System.out.println(encrypt2);
		System.out.println(
				match(rawPassword, "994d5f9f8b54f3a614b09a8c40e2ac357337130ac9e70c8ab9799a4f72ab4b89cfc803bff1392b74"));
	 }

}
