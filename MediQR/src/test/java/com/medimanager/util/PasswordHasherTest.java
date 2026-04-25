package com.medimanager.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link PasswordHasher}.
 */
class PasswordHasherTest {

    @Test
    void hash_generatesNonNullValue() {
        String hash = PasswordHasher.hash("password123");
        assertNotEquals(null, hash);
        assertFalse(hash.isBlank());
    }

    @Test
    void hash_generatesDifferentValuesForSamePassword() {
        String hash1 = PasswordHasher.hash("password123");
        String hash2 = PasswordHasher.hash("password123");
        assertNotEquals(hash1, hash2);
    }

    @Test
    void verify_returnsTrueForCorrectPassword() {
        String hash = PasswordHasher.hash("mySecretPassword");
        assertTrue(PasswordHasher.verify("mySecretPassword", hash));
    }

    @Test
    void verify_returnsFalseForWrongPassword() {
        String hash = PasswordHasher.hash("mySecretPassword");
        assertFalse(PasswordHasher.verify("wrongPassword", hash));
    }

    @Test
    void verify_returnsFalseForTotallyDifferentHash() {
        String hash = PasswordHasher.hash("passwordA");
        assertFalse(PasswordHasher.verify("passwordB", hash));
    }

    @Test
    void hash_withBlankPasswordThrows() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash("   "));
    }

    @Test
    void verify_withBlankInputsThrows() {
        String validHash = PasswordHasher.hash("password123");
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.verify(null, validHash));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.verify("", validHash));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.verify("password123", null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.verify("password123", ""));
    }

    @Test
    void verify_withInvalidHashFormatThrows() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.verify("password123", "invalid"));
    }
}
