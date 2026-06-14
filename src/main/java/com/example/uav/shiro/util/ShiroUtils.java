package com.example.uav.shiro.util;

import org.apache.shiro.crypto.hash.Md5Hash;

/**
 * Shiro 密码工具 —— 负责密码加密和盐值生成。
 *
 * 为什么用 MD5 而不是明文存密码？
 * 即使数据库泄露，攻击者也拿不到原始密码。
 * 为什么加盐（salt）？
 * 防止两个用户用相同密码时密文一样，也防止彩虹表暴力破解。
 * 为什么迭代 3 次？
 * 增加暴力破解成本，每次登录时多算 3 次 MD5 的成本可以忽略。
 */
public class ShiroUtils {

    /** MD5 哈希迭代次数，越多越安全但登录越慢 */
    public static final int HASH_ITERATIONS = 3;

    /**
     * 对密码进行 MD5 加盐哈希。
     *
     * @param password 明文密码
     * @param salt     盐值（每个用户不同）
     * @return 加密后的 32 位十六进制字符串
     */
    public static String md5(String password, String salt) {
        return new Md5Hash(password, salt, HASH_ITERATIONS).toHex();
    }

    /**
     * 生成随机盐值。
     * 思路：取当前毫秒时间 + 随机数 → MD5 → 截前 6 位。
     * 6 位足够让彩虹表不可行，同时保持数据库字段短。
     */
    public static String randomSalt() {
        return new Md5Hash(System.currentTimeMillis() + "" + Math.random()).toHex().substring(0, 6);
    }
}
