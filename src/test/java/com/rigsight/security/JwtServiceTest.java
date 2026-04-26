package com.rigsight.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtService – token lifecycle")
class JwtServiceTest {

    // 32-char secret = 256 bits – minimum for HS256
    private static final String SECRET = "test-secret-key-that-is-long-enough-for-hs256!!";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 24L);
    }

    @Test
    @DisplayName("Generated token is valid immediately after creation")
    void tokenIsValidAfterGeneration() {
        String token = jwtService.generateToken("alice", "ADMIN");
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    @DisplayName("Username extracted from token matches input")
    void extractsCorrectUsername() {
        String token = jwtService.generateToken("alice", "ADMIN");
        assertThat(jwtService.extractUsername(token)).isEqualTo("alice");
    }

    @Test
    @DisplayName("Role extracted from token matches input")
    void extractsCorrectRole() {
        String token = jwtService.generateToken("alice", "ENGINEER");
        assertThat(jwtService.extractRole(token)).isEqualTo("ENGINEER");
    }

    @Test
    @DisplayName("Tampered token is rejected as invalid")
    void tamperedTokenIsInvalid() {
        String token  = jwtService.generateToken("alice", "ADMIN");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertThat(jwtService.isTokenValid(tampered)).isFalse();
    }

    @Test
    @DisplayName("Random string is rejected as invalid")
    void randomStringIsInvalid() {
        assertThat(jwtService.isTokenValid("not.a.jwt")).isFalse();
    }

    @Test
    @DisplayName("Expiry seconds matches configured hours")
    void expirySecondsCalculatedCorrectly() {
        assertThat(jwtService.getExpirySeconds()).isEqualTo(24L * 3600);
    }

    @Test
    @DisplayName("Different users get different tokens")
    void differentUsersGetDifferentTokens() {
        String tokenAlice = jwtService.generateToken("alice", "ADMIN");
        String tokenBob   = jwtService.generateToken("bob",   "OPERATOR");
        assertThat(tokenAlice).isNotEqualTo(tokenBob);
    }
}
