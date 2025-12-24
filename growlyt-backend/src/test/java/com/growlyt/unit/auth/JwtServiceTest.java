package com.growlyt.unit.auth;

import com.growlyt.module.auth.security.JwtProperties;
import com.growlyt.module.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for JwtService.
 */
@DisplayName("JwtService Tests")
class JwtServiceTest {

    private JwtService jwtService;

    private static final String TEST_SECRET = "test-secret-key-that-is-at-least-256-bits-long-for-hmac-sha256-algorithm";
    private static final UUID TEST_USER_ID = UUID.randomUUID();
    private static final String TEST_EMAIL = "test@example.com";
    private static final UUID TEST_ORG_ID = UUID.randomUUID();
    private static final UUID TEST_SESSION_ID = UUID.randomUUID();
    private static final String TEST_ROLE = "OWNER";
    private static final List<String> TEST_PERMISSIONS = List.of("*");

    @BeforeEach
    void setUp() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret(TEST_SECRET);
        jwtProperties.setAccessTokenExpiration(900000L); // 15 minutes
        jwtProperties.setRefreshTokenExpiration(604800000L); // 7 days
        jwtProperties.setExtendedRefreshTokenExpiration(2592000000L); // 30 days
        jwtProperties.setIssuer("growlyt-test");

        jwtService = new JwtService(jwtProperties);
    }

    @Test
    @DisplayName("Should generate valid access token")
    void shouldGenerateValidAccessToken() {
        // Act
        String token = jwtService.generateAccessToken(
                TEST_USER_ID, TEST_EMAIL, TEST_ORG_ID, TEST_ROLE, TEST_PERMISSIONS);

        // Assert
        assertThat(token).isNotBlank();
        Claims claims = jwtService.validateToken(token);
        assertThat(claims).isNotNull();
        assertThat(claims.getSubject()).isEqualTo(TEST_USER_ID.toString());
    }

    @Test
    @DisplayName("Should generate valid refresh token")
    void shouldGenerateValidRefreshToken() {
        // Act
        String token = jwtService.generateRefreshToken(TEST_USER_ID, TEST_SESSION_ID, false);

        // Assert
        assertThat(token).isNotBlank();
        Claims claims = jwtService.validateToken(token);
        assertThat(claims).isNotNull();
    }

    @Test
    @DisplayName("Should extract user ID from token")
    void shouldExtractUserIdFromToken() {
        // Arrange
        String token = jwtService.generateAccessToken(
                TEST_USER_ID, TEST_EMAIL, TEST_ORG_ID, TEST_ROLE, TEST_PERMISSIONS);

        // Act
        UUID extractedUserId = jwtService.extractUserId(token);

        // Assert
        assertThat(extractedUserId).isEqualTo(TEST_USER_ID);
    }

    @Test
    @DisplayName("Should extract organization ID from token")
    void shouldExtractOrganizationIdFromToken() {
        // Arrange
        String token = jwtService.generateAccessToken(
                TEST_USER_ID, TEST_EMAIL, TEST_ORG_ID, TEST_ROLE, TEST_PERMISSIONS);

        // Act
        UUID extractedOrgId = jwtService.extractOrganizationId(token);

        // Assert
        assertThat(extractedOrgId).isEqualTo(TEST_ORG_ID);
    }

    @Test
    @DisplayName("Should extract session ID from refresh token")
    void shouldExtractSessionIdFromRefreshToken() {
        // Arrange
        String token = jwtService.generateRefreshToken(TEST_USER_ID, TEST_SESSION_ID, false);

        // Act
        UUID extractedSessionId = jwtService.extractSessionId(token);

        // Assert
        assertThat(extractedSessionId).isEqualTo(TEST_SESSION_ID);
    }

    @Test
    @DisplayName("Should throw exception for invalid token")
    void shouldThrowExceptionForInvalidToken() {
        // Act & Assert
        assertThatThrownBy(() -> jwtService.validateToken("invalid.token.here"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("Access token should be identified as access token")
    void accessTokenShouldBeIdentifiedAsAccessToken() {
        // Arrange
        String token = jwtService.generateAccessToken(
                TEST_USER_ID, TEST_EMAIL, TEST_ORG_ID, TEST_ROLE, TEST_PERMISSIONS);

        // Act
        boolean isAccess = jwtService.isAccessToken(token);
        boolean isRefresh = jwtService.isRefreshToken(token);

        // Assert
        assertThat(isAccess).isTrue();
        assertThat(isRefresh).isFalse();
    }

    @Test
    @DisplayName("Refresh token should be identified as refresh token")
    void refreshTokenShouldBeIdentifiedAsRefreshToken() {
        // Arrange
        String token = jwtService.generateRefreshToken(TEST_USER_ID, TEST_SESSION_ID, false);

        // Act
        boolean isAccess = jwtService.isAccessToken(token);
        boolean isRefresh = jwtService.isRefreshToken(token);

        // Assert
        assertThat(isRefresh).isTrue();
        assertThat(isAccess).isFalse();
    }

    @Test
    @DisplayName("Token should not be expired immediately after generation")
    void tokenShouldNotBeExpiredImmediately() {
        // Arrange
        String token = jwtService.generateAccessToken(
                TEST_USER_ID, TEST_EMAIL, TEST_ORG_ID, TEST_ROLE, TEST_PERMISSIONS);

        // Act
        boolean isExpired = jwtService.isTokenExpired(token);

        // Assert
        assertThat(isExpired).isFalse();
    }

    @Test
    @DisplayName("Should return correct expiration seconds")
    void shouldReturnCorrectExpirationSeconds() {
        // Act
        long expirationSeconds = jwtService.getAccessTokenExpirationSeconds();

        // Assert
        assertThat(expirationSeconds).isEqualTo(900L); // 15 minutes
    }
}
