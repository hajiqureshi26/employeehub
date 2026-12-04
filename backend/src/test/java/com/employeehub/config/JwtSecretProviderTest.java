package com.employeehub.config;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtSecretProviderTest {
    @Test void requiresSecret() {
        assertThatThrownBy(() -> new JwtSecretProvider(" "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET is required");
    }

    @Test void rejectsMalformedBase64() {
        assertThatThrownBy(() -> new JwtSecretProvider("not base64!"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("must be valid Base64");
    }

    @Test void rejectsKeysShorterThan32Bytes() {
        assertThatThrownBy(() -> new JwtSecretProvider(Base64.getEncoder().encodeToString(new byte[16])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 32 bytes");
    }

    @Test void acceptsSecureBase64Key() {
        var provider = new JwtSecretProvider(Base64.getEncoder().encodeToString(new byte[32]));
        assertThat(provider.key().getEncoded()).hasSize(32);
    }
}
