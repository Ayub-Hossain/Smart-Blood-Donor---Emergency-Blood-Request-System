package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PasswordUtil – Secure password hashing and verification.
 *
 * Uses SHA-256 with a random 16-byte salt to prevent rainbow table
 * attacks. The salt is prepended to the hash and stored as a single
 * Base64-encoded string.
 *
 * Format: Base64(salt + SHA-256(salt + password))
 *
 * Java features: MessageDigest, SecureRandom, Base64 codec, final utility class.
 */
public final class PasswordUtil {

    private static final int SALT_LENGTH = 16;
    private static final String ALGORITHM = "SHA-256";

    // Private constructor – utility class
    private PasswordUtil() {}

    // ---------------------------------------------------------------
    //  Public API
    // ---------------------------------------------------------------

    /**
     * Hashes a plain-text password with a fresh random salt.
     *
     * @param plainPassword  the password to hash
     * @return               Base64-encoded string containing salt + hash
     * @throws RuntimeException if SHA-256 is not available (shouldn't happen)
     */
    public static String hash(String plainPassword) {
        byte[] salt = generateSalt();
        byte[] hash = computeHash(salt, plainPassword);

        // Combine salt + hash into a single byte array
        byte[] combined = new byte[salt.length + hash.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(hash, 0, combined, salt.length, hash.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param plainPassword  the password to verify
     * @param storedHash     the Base64-encoded salt+hash from the database
     * @return               true if the password matches
     */
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) return false;

        // Handle legacy plain-text passwords (migration support)
        if (!isHashed(storedHash)) {
            return plainPassword.equals(storedHash);
        }

        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);
            if (combined.length <= SALT_LENGTH) return false;

            // Extract salt (first 16 bytes)
            byte[] salt = new byte[SALT_LENGTH];
            System.arraycopy(combined, 0, salt, 0, SALT_LENGTH);

            // Extract stored hash (remaining bytes)
            byte[] storedDigest = new byte[combined.length - SALT_LENGTH];
            System.arraycopy(combined, SALT_LENGTH, storedDigest, 0, storedDigest.length);

            // Compute hash with same salt
            byte[] computedDigest = computeHash(salt, plainPassword);

            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(storedDigest, computedDigest);
        } catch (IllegalArgumentException e) {
            // storedHash is not valid Base64 – treat as legacy plain-text
            return plainPassword.equals(storedHash);
        }
    }

    /**
     * Checks whether a stored password looks like a hashed value
     * (Base64, correct length) rather than plain text.
     */
    public static boolean isHashed(String stored) {
        if (stored == null || stored.length() < 44) return false;  // minimum Base64 for 16+32 bytes
        try {
            byte[] decoded = Base64.getDecoder().decode(stored);
            return decoded.length == SALT_LENGTH + 32;  // 16 salt + 32 SHA-256
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------
    //  Private helpers
    // ---------------------------------------------------------------

    private static byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private static byte[] computeHash(byte[] salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
