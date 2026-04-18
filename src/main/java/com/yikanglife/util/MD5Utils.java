package com.yikanglife.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5Utils {
    // 固定盐值，实际项目中可动态生成
    private static final String SALT = "yikang_life_2025";

    public static String encrypt(String password) {
        try {
            // 密码加盐
            String salted = password + SALT;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(salted.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password; // 出错则返回原密码，防止无法登录
        }
    }
}