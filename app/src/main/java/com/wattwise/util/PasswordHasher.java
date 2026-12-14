package com.wattwise.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Handles password hashing and verification using SHA-256 with a random salt.
 * Passwords are never stored in plain text.
 */
public final class PasswordHasher {

    private PasswordHasher() {
        // Utility class
    }

    /**
     * Generates a random salt and returns it as a hex string.
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[Constants.SALT_LENGTH_BYTES];
        random.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * Hashes the given password with the given salt using SHA-256.
     */
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(Constants.HASH_ALGORITHM);
            String combined = salt + password;
            byte[] hash = digest.digest(combined.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to exist on Android, so this should never happen
            throw new IllegalStateException("Hashing algorithm not available", e);
        }
    }

    /**
     * Verifies a plain password against a stored hash and salt.
     */
    public static boolean verifyPassword(String password, String salt, String expectedHash) {
        String actualHash = hashPassword(password, salt);
        return actualHash.equals(expectedHash);
    }

    /**
     * Converts a byte array to a lowercase hex string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}