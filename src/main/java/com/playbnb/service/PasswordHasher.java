package com.playbnb.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Simple SHA-256 hashing utility. (For production use BCrypt; this keeps deps minimal.) */
public final class PasswordHasher {
    private PasswordHasher() {}

    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException(e); }
    }

    public static boolean matches(String plain, String hashed) {
        return hash(plain).equals(hashed);
    }
}
