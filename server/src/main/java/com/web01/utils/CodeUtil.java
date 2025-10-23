package com.web01.utils;

import javax.servlet.http.HttpServletRequest;
import java.util.Random;
import java.util.zip.CRC32;

/**
 * @Author: 杨雄杰
 * @Date: 2020/11/11 3:08 下午
 */
public class CodeUtil {

    public static final String VERIFY_CODES = "1234567890";
    public static final String VERIFY_CODES2 = "1234567890abcdefghijklmnopqrstuvwxyz";

    /**
     * 将获取到的前端参数转为string类型
     *
     * @param request
     * @param key
     * @return
     */
    public static String getString(HttpServletRequest request, String key) {
        try {
            String result = request.getParameter(key);
            if (result != null) {
                result = result.trim();
            }
            if ("".equals(result)) {
                result = null;
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 使用系统默认字符源生成验证码
     *
     * @param verifySize 验证码长度
     * @return
     */
    public static String generateVerifyCode(int verifySize) {
        return generateVerifyCode(verifySize, VERIFY_CODES);
    }

    /**
     * 使用系统默认字符源生成验证码(字母数字)
     *
     * @param verifySize 验证码长度
     * @return
     */
    public static String generateVerifyCodeForAlphanum(int verifySize) {
        return generateVerifyCode(verifySize, VERIFY_CODES2);
    }

    /**
     * 生成用户UID(12位)
     * "MWX"+ 6位随机数+当前时间戳后3位
     *
     * @return
     */
    public static String generateUid() {
        String s = generateVerifyCode(6);
        String time = String.valueOf(System.currentTimeMillis());

        return "MWX" + s + time.substring(s.length() - 3);
    }

    /**
     * 生成用户UID(10位)
     *  CRC 32 编码的(手机号+当前时间)
     * CRC 32 编码 得到的是32位的2进制, 最大值2的32次方-1=14294967295 ,十位数, 所以规定不足十位的前面补0
     *
     * @return
     */
    public static String generateUidByCRC32(String phone) {

        String s = phone + String.valueOf(System.currentTimeMillis());
        System.out.println(s);
        CRC32 crc32 = new CRC32();
        crc32.update(s.getBytes());
        String crcValue = String.format("%010d", crc32.getValue());

        return  crcValue;
    }


    /**
     * 使用指定源生成验证码
     *
     * @param verifySize 验证码长度
     * @param sources    验证码字符源
     * @return
     */
    public static String generateVerifyCode(int verifySize, String sources) {
        if (sources == null || sources.length() == 0) {
            sources = VERIFY_CODES;
        }
        int codesLen = sources.length();
        Random rand = new Random(System.currentTimeMillis());
        StringBuilder verifyCode = new StringBuilder(verifySize);
        for (int i = 0; i < verifySize; i++) {
            verifyCode.append(sources.charAt(rand.nextInt(codesLen - 1)));
        }
        return verifyCode.toString();
    }


    public static void main(String[] args) {
        System.out.println(generateUidByCRC32("15622316075"));
        System.out.println(generateUidByCRC32("15622316075"));
        System.out.println(generateUidByCRC32("156223160751"));
        System.out.println(generateUidByCRC32("156223160752"));


    }
}