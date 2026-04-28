package util;
import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * 密码工具类 - 精简版
 * 只做两件事：加密、验证
 */
public class BCryptPasswordUtil {

    // 加密复杂度，12是推荐的平衡点
    private static final int COST = 12;

    // 私有构造，防止实例化
    private BCryptPasswordUtil() {}

    /**
     * 加密密码
     * @param password 原始密码
     * @return 加密后的密码
     * @throws IllegalArgumentException 密码为空时抛出
     */
    public static String encrypt(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return BCrypt.withDefaults().hashToString(COST, password.toCharArray());
    }

    /**
     * 验证密码
     * @param inputPassword 用户输入的密码
     * @param hashedPassword 数据库存储的加密密码
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String hashedPassword) {
        // 防止空指针异常
        if (inputPassword == null || hashedPassword == null) {
            return false;
        }
        // 防止空字符串
        if (inputPassword.isEmpty() || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.verifyer().verify(inputPassword.toCharArray(), hashedPassword).verified;
        } catch (Exception e) {
            // 捕获所有异常，防止程序崩溃
            return false;
        }
    }
}