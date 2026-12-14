
package com.careerforge.backend.security;

import com.careerforge.backend.config.JwtProperties;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    private static final String TEST_SECRET =
            "careerforge-test-secret-key-at-least-32-bytes-long";

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {

        JwtProperties jwtProperties = new JwtProperties();

        jwtProperties.setSecret(TEST_SECRET);
        jwtProperties.setExpiration(86400000L);

        jwtService = new JwtService(jwtProperties);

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

        JwtProperties expiredProperties = new JwtProperties();

        expiredProperties.setSecret(TEST_SECRET);
        expiredProperties.setExpiration(-1000L);

        JwtService expiredJwtService =
                new JwtService(expiredProperties);

        String token = expiredJwtService.generateToken(userDetails);

        assertThrows(
                ExpiredJwtException.class,
                () -> expiredJwtService.extractUsername(token)
        );
    }
}
