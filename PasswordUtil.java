package com.expense.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for secure password hashing and verification.
 * Uses SHA-256 with a random 16-byte salt for security.
 * Format of stored hash: "BASE64_SALT:BASE64_HASH"
 */
public class PasswordUtil {

    /**
     * Hashes a plain-text password with a random salt.
     * @param password The plain-text password to hash
     * @return A salted hash string in format "salt:hash"
     */
    public static String hashPassword(String password) {
        try {
            // Generate a cryptographically strong random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            // Hash password with salt using SHA-256
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));

            // Encode both salt and hash as Base64 strings
            String saltStr = Base64.getEncoder().encodeToString(salt);
            String hashStr = Base64.getEncoder().encodeToString(hashedPassword);

            return saltStr + ":" + hashStr;
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Verifies a plain-text password against a stored hash.
     * @param password The plain-text password to verify
     * @param storedHash The stored "salt:hash" string
     * @return true if the password matches, false otherwise
     */
    public static boolean checkPassword(String password, String storedHash) {
        try {
            String[] parts = storedHash.split(":");
            if (parts.length != 2) return false;

            // Decode the stored salt
            byte[] salt = Base64.getDecoder().decode(parts[0]);

            // Hash the input password with the same salt
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes("UTF-8"));

            String hashStr = Base64.getEncoder().encodeToString(hashedPassword);
            return hashStr.equals(parts[1]);
        } catch (Exception e) {
            return false;
        }
    }
}
