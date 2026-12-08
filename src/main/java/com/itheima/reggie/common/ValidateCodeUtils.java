package com.itheima.reggie.common;

import org.apache.commons.lang.RandomStringUtils;

import java.util.Random;

/**
 * 随机生成验证码工具类
 */
public class ValidateCodeUtils {

    /**
     * 随机生成验证码
     * @param length 长度为4位或者6位
     */
    public static Integer generateValidateCode(int length) {
        Integer code = null;
        if (length == 4) {
            code = new Random().nextInt(9999); // 生成随机数，最大为9999
            if (code < 1000) {
                code = code + 1000; // 保证随机数为4位数字
            }
        } else if (length == 6) {
            code = new Random().nextInt(999999); // 生成随机数，最大为999999
            if (code < 100000) {
                code = code + 100000; // 保证随机数为6位数字
            }
        } else {
            throw new RuntimeException("只能生成4位或6位数字验证码");
        }
        return code;
    }

    /**
     * 随机生成指定长度字符串验证码（纯数字）
     */
    public static String generateValidateCode4String(int length) {
        return RandomStringUtils.randomNumeric(length);
    }

    /**
     * 随机生成包含数字和字母的验证码（注册用），长度不少于6位
     * 字符集去除了易混淆的 0/O、1/I/l 等
     */
    public static String generateCaptcha(int length) {
        if (length < 6) {
            length = 6;
        }
        String letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz";
        String digits = "23456789";
        String all = letters + digits;

        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(all.charAt(random.nextInt(all.length())));
        }
        // 保证至少包含一个字母和一个数字
        sb.setCharAt(0, letters.charAt(random.nextInt(letters.length())));
        sb.setCharAt(1, digits.charAt(random.nextInt(digits.length())));
        // 打乱顺序
        char[] arr = sb.toString().toCharArray();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
        return new String(arr);
    }

    /**
     * 校验密码强度：不少于8位，且必须同时包含大写字母、小写字母和特殊字符
     * @return 校验通过返回null，否则返回错误提示信息
     */
    public static String validatePassword(String password) {
        if (password == null || password.length() < 8) {
            return "密码长度不能少于8位";
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (!Character.isDigit(c)) {
                hasSpecial = true; // 非字母非数字即视为特殊字符
            }
        }
        if (!hasUpper) {
            return "密码必须包含大写字母";
        }
        if (!hasLower) {
            return "密码必须包含小写字母";
        }
        if (!hasSpecial) {
            return "密码必须包含特殊字符";
        }
        return null;
    }
}
