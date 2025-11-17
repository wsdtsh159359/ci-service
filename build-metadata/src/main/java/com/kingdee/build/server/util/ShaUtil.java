package com.kingdee.build.server.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author ：各帅帅
 * @version 1.0$
 * @date ：Created in 2022/3/4 10:41
 * @description sha值得工具类
 * @modified By：
 */
@Slf4j
public class ShaUtil {
    /**
     * 传入文本内容，返回 SHA-256 串
     *
     * @param strText 加密文本
     * @return 返回结果
     */
    public static String sha256(final String strText) {
        return sha(strText, "SHA-256");
    }

    /**
     * 传入文本内容，返回 SHA-512 串
     *
     * @param strText 加密文本
     * @return 加密后
     */
    public static String sha512(final String strText) {
        return sha(strText, "SHA-512");
    }

    /**
     * md5加密
     *
     * @param strText 源文本
     * @return 返回加密后结果
     */
    public static String shaMd5(String strText) {
        return sha(strText, "MD5");
    }

    /**
     * 字符串sha加密
     *
     * @param strText 加密文本
     * @param strType 加密类型
     * @return 返回加密后字符串
     */
    private static String sha(final String strText, final String strType) {
        // 是否是有效字符串
        if (strText != null && strText.length() > 0) {
            try {
                // SHA 加密开始
                // 创建加密对象 并传入加密类型
                MessageDigest messageDigest = MessageDigest.getInstance(strType);
                // 传入要加密的字符串
                messageDigest.update(strText.getBytes());
                // 得到 byte 类型结果
                byte[] byteBuffer = messageDigest.digest();

                // byte转 string
                StringBuilder strHexString = new StringBuilder();
                // 拼接 byte buffer
                for (byte b : byteBuffer) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) {
                        strHexString.append('0');
                    }
                    strHexString.append(hex);
                }
                return strHexString.toString();
            } catch (NoSuchAlgorithmException e) {
                log.error("加密失败！", e);
            }
        }
        return null;
    }

    /**
     * 实现HMACSHA256加密算法
     *
     * @param data
     * @param key
     * @return
     * @throws Exception
     */
    public static String hmacSha256StrByKey(String data, String key) throws Exception {

        Mac sha256Hmac = Mac.getInstance("HmacSHA256");

        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        sha256Hmac.init(secretKey);

        byte[] array = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();

        for (byte item : array) {
            sb.append(Integer.toHexString((item & 0xFF) | 0x100).substring(1, 3));
        }
        return sb.toString();

    }
}
