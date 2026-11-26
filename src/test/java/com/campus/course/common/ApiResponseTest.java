package com.campus.course.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ApiResponseTest {

    @Test
    void successUsesZeroCode() {
        ApiResponse<String> response = ApiResponse.success("ok");

        assertEquals(0, response.code());
        assertEquals("success", response.message());
        assertEquals("ok", response.data());
    }

    @Test
    void failureUsesProvidedCodeAndMessage() {
        ApiResponse<Void> response = ApiResponse.failure(400, "invalid request");

        assertEquals(400, response.code());
        assertEquals("invalid request", response.message());
        assertNull(response.data());
    }

    @Test
    void failureCanIncludeDiagnosticData() {
        ApiResponse<String> response = ApiResponse.failure(503, "unavailable", "DOWN");

        assertEquals(503, response.code());
        assertEquals("unavailable", response.message());
        assertEquals("DOWN", response.data());
    }
}

