package com.careerforge.backend.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String TEST_SECRET =
            "careerforge-test-secret-key-at-least-32-bytes-long";

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService, "secretKey", TEST_SECRET
        );

        ReflectionTestUtils.setField(
                jwtService, "jwtExpiration", 86400000L
        );

        userDetails = User.withUsername("student@example.com")
                .password("password")
                .authorities("ROLE_STUDENT")
                .build();
    }

    @Test
    void shouldGenerateTokenSuccessfully() {
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractCorrectUsername() {
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("student@example.com", username);
    }

    @Test
    void shouldValidateCorrectToken() {
        String token = jwtService.generateToken(userDetails);

        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void shouldRejectTokenForDifferentUsername() {
        String token = jwtService.generateToken(userDetails);

        UserDetails anotherUser =
                User.withUsername("another@example.com")
                        .password("password")
                        .authorities("ROLE_STUDENT")
                        .build();

        assertFalse(jwtService.isTokenValid(token, anotherUser));
    }

    @Test
    void shouldRejectExpiredToken() {
        ReflectionTestUtils.setField(
                jwtService, "jwtExpiration", -1000L
        );

        String token = jwtService.generateToken(userDetails);

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.extractUsername(token)
        );
    }
}