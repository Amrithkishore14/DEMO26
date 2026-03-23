package com.ntu.meetup.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class providing SHA-256 password hashing.
 *
 * <p>SHA-256 is a deterministic, one-way function: the same input always
 * produces the same hex digest, and recovering the original plaintext from
 * the digest is computationally infeasible (pre-image resistance). This
 * makes it suitable for storing password verifiers.</p>
 *
 * <p>Note: for a production-grade system, a memory-hard function such as
 * bcrypt or Argon2 would be preferable because SHA-256 is fast, which
 * makes brute-force enumeration cheaper. For this coursework, SHA-256 via
 * {@link MessageDigest} is used as specified in the requirements.</p>
 *
 * <p>All methods are stateless and thread-safe (each call creates a fresh
 * {@link MessageDigest} instance, since the class is not thread-safe itself).</p>
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "SHA-256";

    private PasswordHasher() {
        // Utility class — prevent instantiation
    }

    /**
     * Computes the SHA-256 hex digest of the provided plaintext password.
     *
     * <p>The password is encoded as UTF-8 bytes before hashing, ensuring
     * consistent results across JVM implementations regardless of the
     * platform's default charset.</p>
     *
     * @param plaintext the password to hash — must not be null
     * @return lowercase hexadecimal SHA-256 digest, 64 characters long
     * @throws IllegalStateException if SHA-256 is unavailable (should never occur
     *         on a standard JVM, but converts the checked exception to unchecked)
     */
    public static String hash(String plaintext) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hashBytes = digest.digest(plaintext.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is mandated by the Java SE spec — this cannot occur on a compliant JVM
            throw new IllegalStateException("SHA-256 algorithm unavailable on this JVM", e);
        }
    }

    /**
     * Verifies that a plaintext password matches a stored hash.
     *
     * <p>Timing-consistent comparison is not implemented here (the spec does
     * not require it), but in a production system a constant-time comparison
     * should be used to prevent timing-oracle attacks.</p>
     *
     * @param plaintext    the plaintext candidate password
     * @param storedHash   the stored SHA-256 hex digest to compare against
     * @return {@code true} if the hash of {@code plaintext} equals {@code storedHash}
     */
    public static boolean matches(String plaintext, String storedHash) {
        return hash(plaintext).equals(storedHash);
    }

    /**
     * Converts a byte array to its lowercase hexadecimal string representation.
     *
     * @param bytes the bytes to encode
     * @return hex string with exactly {@code bytes.length * 2} characters
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
