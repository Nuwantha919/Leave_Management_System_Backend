package com.example.leave_management_system.Services;

import com.example.leave_management_system.Entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TokenService.
 * Tests token generation, parsing, and validation.
 */
class TokenServiceTest {

    private TokenService tokenService;
    private User testUser;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("john@example.com");
        testUser.setRole("ADMIN");
    }

    @Test
    void generateToken_shouldCreateValidToken() {
        // When
        String token = tokenService.generateToken(testUser);

        // Then
        assertNotNull(token);
        assertTrue(token.startsWith("SESSION_FLAG_"));
        assertTrue(token.contains("ADMIN"));
        assertTrue(token.contains("john@example.com"));
        assertEquals("SESSION_FLAG_ADMIN_john@example.com", token);
    }

    @Test
    void extractUsername_shouldReturnCorrectUsername() {
        // Given
        String token = "SESSION_FLAG_ADMIN_john@example.com";

        // When
        String username = tokenService.extractUsername(token);

        // Then
        assertEquals("john@example.com", username);
    }

    @Test
    void extractRole_shouldReturnCorrectRole() {
        // Given
        String token = "SESSION_FLAG_ADMIN_john@example.com";

        // When
        String role = tokenService.extractRole(token);

        // Then
        assertEquals("ADMIN", role);
    }

    @Test
    void isValidTokenFormat_shouldReturnTrueForValidToken() {
        // Given
        String validToken = "SESSION_FLAG_USER_jane@example.com";

        // When
        boolean isValid = tokenService.isValidTokenFormat(validToken);

        // Then
        assertTrue(isValid);
    }

    @Test
    void isValidTokenFormat_shouldReturnFalseForInvalidToken() {
        // Test various invalid formats
        assertFalse(tokenService.isValidTokenFormat(null));
        assertFalse(tokenService.isValidTokenFormat(""));
        assertFalse(tokenService.isValidTokenFormat("INVALID_TOKEN"));
        assertFalse(tokenService.isValidTokenFormat("SESSION_FLAG_"));
        assertFalse(tokenService.isValidTokenFormat("SESSION_FLAG_ADMIN"));
    }

    @Test
    void extractUsername_shouldThrowExceptionForInvalidToken() {
        // Given
        String invalidToken = "INVALID_TOKEN";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            tokenService.extractUsername(invalidToken);
        });
    }

    @Test
    void extractRole_shouldThrowExceptionForInvalidToken() {
        // Given
        String invalidToken = "INVALID_TOKEN";

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            tokenService.extractRole(invalidToken);
        });
    }

    @Test
    void generateToken_shouldHandleUserRole() {
        // Given
        testUser.setRole("USER");
        testUser.setUsername("employee@example.com");

        // When
        String token = tokenService.generateToken(testUser);

        // Then
        assertEquals("SESSION_FLAG_USER_employee@example.com", token);
        assertEquals("USER", tokenService.extractRole(token));
        assertEquals("employee@example.com", tokenService.extractUsername(token));
    }

    @Test
    void tokenGeneration_shouldBeConsistent() {
        // When - Generate token twice for same user
        String token1 = tokenService.generateToken(testUser);
        String token2 = tokenService.generateToken(testUser);

        // Then - Should be identical
        assertEquals(token1, token2);
    }

    @Test
    void extractUsername_shouldHandleUnderscoresInEmail() {
        // Given - Email with underscores
        String token = "SESSION_FLAG_ADMIN_john_doe@example.com";

        // When
        String username = tokenService.extractUsername(token);

        // Then
        assertEquals("john_doe@example.com", username);
    }
}
