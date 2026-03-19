package util;

import java.util.regex.Pattern;

public class ValidationUtil {
    // 简单手机号正则：以1开头，第二位3-9，后面9位数字（共11位）
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        return Pattern.matches(PHONE_REGEX, phone);
    }

    // 可添加其他校验方法，如非空、正整数等
}