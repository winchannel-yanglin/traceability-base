package com.winchannel.traceability.commons.core;

import org.apache.commons.codec.binary.Base64;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class AESTool {

	public static final String KEY_ALGORITHM = "AES";

	public static final String CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";

	private AESTool() {
	}

	private static Key toKey(byte[] key) {
		SecretKey secretKey = new SecretKeySpec(key, KEY_ALGORITHM);
		return secretKey;
	}

//	/**
//	 * 密钥多平台移植测试
//	 * @param args
//	 * @throws NoSuchPaddingException
//	 * @throws NoSuchAlgorithmException
//	 * @throws InvalidKeyException
//	 * @throws BadPaddingException
//	 * @throws IllegalBlockSizeException
//	 * @throws IOException
//	 */
//	public static void main(String[] args) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException, IOException {
////		SecretKeySpec k = new SecretKeySpec(KeysUtil.key(), KEY_ALGORITHM);
//		/**
//		 * 读取32位字节码密钥文件，获取32位AES密钥
//		 */
//		FileInputStream fs = new FileInputStream(new File("D:\\sec.zip"));
//		FileChannel channel = fs.getChannel();
//		long size = channel.size();
//		ByteBuffer byteBuffer = ByteBuffer.allocate((int)size);
//		byte[] keyByte =byteBuffer.array();
//		SecretKeySpec k = new SecretKeySpec(keyByte, KEY_ALGORITHM);
//		Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
//		cipher.init(Cipher.ENCRYPT_MODE, k);
//		byte[] bytes = cipher.doFinal("aaaaab11214@#$%".getBytes());
//		byte[] Base64Bytes = Base64.encodeBase64(bytes);
//		System.out.println(new String(Base64Bytes));
//
//		// 解密
//		bytes = Base64.decodeBase64(Base64Bytes);
//		Cipher cipher2 = Cipher.getInstance(CIPHER_ALGORITHM);
//		cipher2.init(Cipher.DECRYPT_MODE, k);
//		byte[] bytes2 = cipher2.doFinal(bytes);
//		System.out.println(new String(bytes2));
//	}

	public static byte[] encrypt(byte[] data, byte[] key) {
		Key k = toKey(key);
		Cipher cipher;
		try {
			cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, k);
			return cipher.doFinal(data);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			e.printStackTrace();
		} catch (BadPaddingException e) {
			e.printStackTrace();
		}
		return null;
	}

	public static byte[] decrypt(byte[] data, byte[] key) {
		Key k = toKey(key);
		Cipher cipher = null;
		try {
			cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, k);
			return cipher.doFinal(data);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			e.printStackTrace();
		} catch (BadPaddingException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 输入流进行加密并保存到输出流
	 *
	 * @param salt
	 *            (密钥),需要通过MD5Tool.getMD5Str("字符密钥")转换为字节数组
	 * @param is
	 *            输入流
	 * @param out
	 *            输出流
	 *
	 * @throws Exception
	 */
	public void encryptFile(byte[] salt, InputStream is, OutputStream out) throws Exception {
		CipherInputStream cis = null;
		try {
			Key k = toKey(salt);
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, k);
			cis = new CipherInputStream(is, cipher);
			byte[] buffer = new byte[1024];
			int r;
			while ((r = cis.read(buffer)) > 0) {
				out.write(buffer, 0, r);
			}
			/*
			 * int len = 0; while ((r = cis.read(buffer)) > 0) {
			 * out.write(buffer, 0, r); break; } boolean first = true; while ((r
			 * = is.read(buffer)) > 0) { if(!first) out.write(buffer, 0, r);
			 * first = false; }
			 */
		} catch (Exception e) {
			throw e;
		} finally {
			if (cis != null) {
				cis.close();
			}
		}

	}

	/**
	 * 输入流进行解密并保存到输出流
	 *
	 * @param salt(密钥),需要通过MD5Tool.getMD5Str("字符密钥")转换为字节数组
	 * @param is
	 *            输入流
	 * @param out
	 *            输出流
	 *
	 * @throws Exception
	 */
	public void decryptFile(byte[] salt, InputStream is, OutputStream out) throws Exception {
		CipherOutputStream cos = null;
		try {
			Key k = toKey(salt);
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, k);
			cos = new CipherOutputStream(out, cipher);
			byte[] buffer = new byte[1024];
			int r;
			while ((r = is.read(buffer)) >= 0) {
				cos.write(buffer, 0, r);
			}

		} catch (Exception e) {
			throw e;
		} finally {
			if (cos != null) {
				cos.close();
			}

		}
	}

	/**
	 * 文件file进行加密并保存目标文件destFile中
	 *
	 * @param salt(密钥),需要通过MD5Tool.getMD5Str("字符密钥")转换为字节数组
	 * @param file
	 *            待转换文件路径
	 * @param destFile
	 *            转换后文件路径
	 *
	 * @throws Exception
	 */
	public void encryptFile(byte[] salt, String file, String destFile) throws Exception {
		InputStream is = null;
		OutputStream out = null;
		CipherInputStream cis = null;
		try {
			Key k = toKey(salt);
			/*
			 * Security.addProvider(new
			 * org.bouncycastle.jce.provider.BouncyCastleProvider()); Cipher
			 * cipher=Cipher.getInstance(CIPHER_ALGORITHM2, "BC");
			 */
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.ENCRYPT_MODE, k);
			is = new FileInputStream(file);
			out = new FileOutputStream(destFile);
			cis = new CipherInputStream(is, cipher);
			byte[] buffer = new byte[1024];
			// 全部加密
			int r;
			while ((r = cis.read(buffer)) > 0) {
				out.write(buffer, 0, r);
			}

		} catch (Exception e) {
			throw e;
		} finally {
			if (cis != null) {
				cis.close();
			}
			if (is != null) {
				is.close();
			}
			if (out != null) {
				out.close();
			}
		}

	}

	/**
	 * 文件采用AES算法解密文件
	 *
	 * @param salt(密钥),需要通过MD5Tool.getMD5Str("字符密钥")转换为字节数组
	 * @param file
	 *            待解密文件路径
	 * @param dest
	 *            解密后文件路径
	 *
	 * @throws Exception
	 */
	public void decryptFile(byte[] salt, String file, String dest) throws Exception {
		InputStream is = null;
		OutputStream out = null;
		CipherOutputStream cos = null;
		try {
			Key k = toKey(salt);
			/*
			 * Security.addProvider(new
			 * org.bouncycastle.jce.provider.BouncyCastleProvider()); Cipher
			 * cipher=Cipher.getInstance(CIPHER_ALGORITHM2, "BC");
			 */
			Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
			cipher.init(Cipher.DECRYPT_MODE, k);
			is = new FileInputStream(file);
			out = new FileOutputStream(dest);
			cos = new CipherOutputStream(out, cipher);
			byte[] buffer = new byte[1024];
			int r;
			while ((r = is.read(buffer)) >= 0) {
				cos.write(buffer, 0, r);
			}
		} catch (Exception e) {
			throw e;
		} finally {
			if (cos != null) {
				cos.close();
			}
			if (out != null) {
				out.close();
			}
			if (is != null) {
				is.close();
			}
		}
	}

	/**
	 * 文件部分加密
	 *
	 * @param salt
	 * @param is
	 * @param out
	 *
	 * @return 加密后长度
	 *
	 * @throws Exception
	 */
	public int encryptFilePart(byte[] salt, InputStream is, OutputStream out) throws Exception {
		int length = 0;
		byte[] firstBuffer = new byte[1024];
		try {
			// 部分加密
			byte[] buffer = new byte[1024];
			int r;
			int len = 0;
			while ((r = is.read(buffer)) > 0) {
				if (len < 1) {
					firstBuffer = buffer;
					byte[] ebuffer = AESTool.encrypt(buffer, salt);
					length = ebuffer.length;
					out.write(ebuffer, 0, length);
					buffer = new byte[1024];
				} else {
					if (r == 1024) {
						out.write(byteXOR(buffer, firstBuffer), 0, r);
					} else {
						out.write(buffer, 0, r);
					}
				}

				len++;
			}
		} catch (Exception e) {
			throw e;
		} finally {

		}
		return length;
	}

	public int encryptFilePart(byte[] salt, String file, String destFile) throws Exception {
		InputStream is = null;
		OutputStream out = null;
		int length = 0;
		byte[] firstBuffer = new byte[1024];
		try {
			is = new FileInputStream(file);
			out = new FileOutputStream(destFile);
			// 部分加密
			byte[] buffer = new byte[1024];
			int r;
			int len = 0;
			while ((r = is.read(buffer)) > 0) {
				if (len < 1) {
					firstBuffer = buffer;
					byte[] ebuffer = AESTool.encrypt(buffer, salt);
					length = ebuffer.length;
					out.write(ebuffer, 0, length);
					buffer = new byte[1024];
				} else {
					if (r == 1024) {
						out.write(byteXOR(buffer, firstBuffer), 0, r);
					} else {
						out.write(buffer, 0, r);
					}
				}

				len++;
			}
		} catch (Exception e) {
			throw e;
		} finally {
			if (is != null) {
				is.close();
			}
			if (out != null) {
				out.close();
			}
		}
		return length;
	}

	/**
	 * 部分解密
	 *
	 * @param salt
	 * @param file
	 * @param dest
	 *
	 * @throws Exception
	 */
	public void decryptFilePart(byte[] salt, String file, String dest, int length) throws Exception {
		InputStream is = null;
		OutputStream out = null;
		try {
			is = new FileInputStream(file);
			out = new FileOutputStream(dest);
			byte[] firstBuffer = null;
			byte[] buffer = new byte[length];
			int r;
			int len = 0;
			while ((r = is.read(buffer)) >= 0) {
				if (len < 1) {
					byte[] dbuffer = AESTool.decrypt(buffer, salt);
					firstBuffer = dbuffer;// 参与异或
					out.write(dbuffer, 0, dbuffer.length);
					buffer = new byte[1024];
				} else {
					if (r == 1024) {
						out.write(byteXOR(buffer, firstBuffer), 0, r);

					} else {
						out.write(buffer, 0, r);
					}
				}
				len++;
			}
		} catch (Exception e) {
			throw e;
		} finally {
			if (out != null) {
				out.close();
			}
			if (is != null) {
				is.close();
			}
		}
	}

	/**
	 * 文件流部分解密
	 *
	 * @param salt
	 * @param is
	 * @param out
	 * @param length
	 *            需解密内容长度
	 *
	 * @throws Exception
	 */
	public void decryptFilePart(byte[] salt, InputStream is, OutputStream out, int length) throws Exception {
		try {
			byte[] firstBuffer = null;
			byte[] buffer = new byte[length];
			int r;
			int len = 0;
			while ((r = is.read(buffer)) >= 0) {
				if (len < 1) {
					byte[] dbuffer = AESTool.decrypt(buffer, salt);
					firstBuffer = dbuffer;// 参与异或
					out.write(dbuffer, 0, dbuffer.length);
					buffer = new byte[1024];
				} else {
					if (r == 1024) {
						out.write(byteXOR(buffer, firstBuffer), 0, r);

					} else {
						out.write(buffer, 0, r);
					}
				}
				len++;
			}
		} catch (Exception e) {
			throw e;
		} finally {

		}
	}

	/**
	 * byte数组异或
	 *
	 * @param param1
	 *            待异或参数1
	 * @param param2
	 *            待异或参数2
	 *
	 * @return 异或结果或 待异或参数1
	 */
	public byte[] byteXOR(byte[] param1, byte[] param2) {
		if (param1.length != param2.length) {
			System.out.println("不能进行模二加！");
			return param1;// 返回未异或参数1
		}

		byte[] byteXOR = new byte[param1.length];
		byte temp3;

		for (int i = 0; i < param1.length; i++) {
			byte temp1 = param1[i];
			byte temp2 = param2[i];
			temp3 = (byte) (temp1 ^ temp2);
			byteXOR[i] = temp3;
		}

		return byteXOR;
	}

}
