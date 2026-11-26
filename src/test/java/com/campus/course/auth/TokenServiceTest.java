package com.campus.course.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.campus.course.common.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class TokenServiceTest {

    private final TokenService tokenService = new TokenService(
            new ObjectMapper(),
            "test-secret-with-enough-length",
            3600
    );

    @Test
    void issuesAndParsesToken() {
        String token = tokenService.issue(7L, "STUDENT");

        AuthUser user = tokenService.parse(token);

        assertEquals(7L, user.userId());
        assertEquals("STUDENT", user.role());
    }

    @Test
    void rejectsTamperedToken() {
        String token = tokenService.issue(7L, "STUDENT");

        assertThrows(BusinessException.class, () -> tokenService.parse(token + "x"));
    }
}
