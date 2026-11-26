package com.campus.course.auth;

import com.campus.course.common.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final long ttlSeconds;

    public TokenService(
            ObjectMapper objectMapper,
            @Value("${app.auth.secret}") String secret,
            @Value("${app.auth.token-ttl-seconds}") long ttlSeconds
    ) {
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(long userId, String role) {
        try {
            String header = encode(objectMapper.writeValueAsBytes(
                    Map.of("alg", "HS256", "typ", "JWT")
            ));
            String payload = encode(objectMapper.writeValueAsBytes(Map.of(
                    "sub", userId,
                    "role", role,
                    "exp", Instant.now().getEpochSecond() + ttlSeconds
            )));
            String signingInput = header + "." + payload;
            return signingInput + "." + encode(sign(signingInput));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to issue token", exception);
        }
    }

    public AuthUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw unauthorized();
            }
            byte[] expected = sign(parts[0] + "." + parts[1]);
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expected, actual)) {
                throw unauthorized();
            }

            JsonNode payload = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (payload.path("exp").asLong() <= Instant.now().getEpochSecond()) {
                throw unauthorized();
            }
            return new AuthUser(
                    payload.path("sub").asLong(),
                    payload.path("role").asText()
            );
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw unauthorized();
        }
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }

    private String encode(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private BusinessException unauthorized() {
        return new BusinessException(401, "login required or token expired");
    }
}
