package com.campus.course.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashesAndVerifiesPassword() {
        String stored = hasher.hash("student123");

        assertTrue(hasher.matches("student123", stored));
        assertFalse(hasher.matches("wrong-password", stored));
    }
}
