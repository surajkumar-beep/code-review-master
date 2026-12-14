package com.codereview.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService("unit-test-secret-key-that-is-long-enough-for-hs256", 60000);

    @Test
    void tokenCarriesTheEmailAsSubject() {
        String token = jwtService.generateToken("suraj@test.com");

        assertThat(jwtService.extractEmail(token)).isEqualTo("suraj@test.com");
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        JwtService otherService = new JwtService("a-different-secret-key-that-is-also-long-enough-for-hs256", 60000);
        String foreignToken = otherService.generateToken("suraj@test.com");

        assertThatThrownBy(() -> jwtService.extractEmail(foreignToken)).isInstanceOf(JwtException.class);
    }
}