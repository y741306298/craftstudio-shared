package com.piliofpala.craftstudio.shared.infra.crypto;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class HashUtils {
    public static String SHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes());
            return HexFormat.of().formatHex(hashBytes); // Java 17+ 推荐
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
