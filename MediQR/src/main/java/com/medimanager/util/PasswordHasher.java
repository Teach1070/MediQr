package com.medimanager.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utility class for hashing and verifying passwords securely.
 * <p>
 * Uses PBKDF2 with HMAC-SHA256, a random salt and 65,536 iterations.
 * The returned hash string has the format:
 * <pre>{@code base64(salt) + "$" + base64(hash)}</pre>
 *
 * <p>This class is stateless and thread-safe.</p>
 *
 * @author Adem
 * @version 1.0
 */
public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final Base64.Encoder ENCODER = Base64.getEncoder();
    private static final Base64.Decoder DECODER = Base64.getDecoder();

    private PasswordHasher() {
        // Utility class – prevent instantiation
    }

    /**
     * Hashes a plain-text password.
     *
     * @param password the plain-text password
     * @return the encoded hash string (salt + hash), never {@code null}
     * @throws IllegalArgumentException if the password is null or blank
     */
    public static String hash(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or blank");
        }

        byte[] salt = generateSalt();
        byte[] hash = hash(password, salt);

        return ENCODER.encodeToString(salt) + "$" + ENCODER.encodeToString(hash);
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param password     the plain-text password to verify
     * @param passwordHash the stored hash string produced by {@link #hash(String)}
     * @return {@code true} if the password matches the hash
     * @throws IllegalArgumentException if either argument is null/blank or the hash format is invalid
     */
    public static boolean verify(String password, String passwordHash) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or blank");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be null or blank");
        }

        String[] parts = passwordHash.split("\\$");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid hash format");
        }

        byte[] salt = DECODER.decode(parts[0]);
        byte[] expectedHash = DECODER.decode(parts[1]);
        byte[] actualHash = hash(password, salt);

        return constantTimeEquals(expectedHash, actualHash);
    }

    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    /**
     * Compares two byte arrays in constant time to prevent timing attacks.
     */
    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }
}
