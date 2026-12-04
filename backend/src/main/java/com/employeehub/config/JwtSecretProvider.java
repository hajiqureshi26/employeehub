package com.employeehub.config;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;

/** Validates the JWT key once and gives startup failures an actionable message. */
@Component
public class JwtSecretProvider {
    private final SecretKey key;

    public JwtSecretProvider(@Value("${app.jwt.secret:}") String configuredSecret) {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET is required. Set it to a Base64-encoded random secret containing at least 32 bytes.");
        }

        final byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(configuredSecret.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("JWT_SECRET must be valid Base64. Generate a secure value with the PowerShell instructions in README.md.", exception);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes. Generate a secure value with the PowerShell instructions in README.md.");
        }
        this.key = Keys.hmacShaKeyFor(decoded);
    }

    public SecretKey key() {
        return key;
    }
}
