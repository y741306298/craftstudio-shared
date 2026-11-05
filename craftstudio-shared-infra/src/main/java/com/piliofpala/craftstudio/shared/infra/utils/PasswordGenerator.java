package com.piliofpala.craftstudio.shared.infra.utils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 重置密码的密码生成规则工具类
 * <p>
 * 生成规则：
 * <ul>
 *   <li>默认长度 12 位,可通过generate(int) 指定</li>
 *   <li>字符集包含大写字母、小写字母、数字、特殊字符四类</li>
 *   <li>每类字符至少出现一次，保证复杂度</li>
 *   <li>使用 {@link SecureRandom} 保证密码学安全</li>
 * </ul>
 */
public class PasswordGenerator {

    private static final char[] UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final char[] LOWERCASE = "abcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final char[] DIGITS = "0123456789".toCharArray();
    private static final char[] SPECIAL = "!@#$%^&*()-_=+".toCharArray();
    private static final char[][] ALL_GROUPS = {UPPERCASE, LOWERCASE, DIGITS, SPECIAL};

    private static final int DEFAULT_LENGTH = 12;
    private static final int MIN_LENGTH = 8;

    private PasswordGenerator() {
    }

    /**
     * 按默认规则生成 12 位随机密码
     *
     * @return 符合规则的随机密码
     */
    public static String generate() {
        return generate(DEFAULT_LENGTH);
    }

    /**
     * 按规则生成指定位数的随机密码
     *
     * @param length 密码长度，不小于 8
     * @return 符合规则的随机密码
     * @throws IllegalArgumentException 当长度小于 8 时
     */
    public static String generate(int length) {
        if (length < MIN_LENGTH) {
            throw new IllegalArgumentException("密码长度不能小于 " + MIN_LENGTH);
        }

        SecureRandom random = new SecureRandom();
        List<Character> chars = new ArrayList<>(length);

        fillMandatoryOneFromEachGroup(chars, random);
        fillRemaining(chars, length, random);
        Collections.shuffle(chars, random);

        return buildPassword(chars);
    }

    private static void fillMandatoryOneFromEachGroup(List<Character> chars, SecureRandom random) {
        for (char[] group : ALL_GROUPS) {
            chars.add(randomChar(group, random));
        }
    }

    private static void fillRemaining(List<Character> chars, int length, SecureRandom random) {
        for (int i = chars.size(); i < length; i++) {
            char[] group = ALL_GROUPS[random.nextInt(ALL_GROUPS.length)];
            chars.add(randomChar(group, random));
        }
    }

    private static String buildPassword(List<Character> chars) {
        StringBuilder sb = new StringBuilder(chars.size());
        for (char c : chars) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static char randomChar(char[] chars, SecureRandom random) {
        return chars[random.nextInt(chars.length)];
    }

    public static void main(String[] args) {
        System.out.println(generate());
    }
}
