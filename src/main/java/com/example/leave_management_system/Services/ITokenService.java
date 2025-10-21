package com.example.leave_management_system.Services;

import com.example.leave_management_system.Entities.User;

/**
 * Interface for Token Service.
 * Handles token generation and parsing operations.
 * Centralizes token management logic (Single Responsibility Principle).
 */
public interface ITokenService {

    /**
     * Generates an authentication token for a user
     * @param user The user to generate token for
     * @return Generated token string
     */
    String generateToken(User user);

    /**
     * Parses a token to extract username
     * @param token The token to parse
     * @return Username extracted from token
     */
    String extractUsername(String token);

    /**
     * Parses a token to extract role
     * @param token The token to parse
     * @return Role extracted from token
     */
    String extractRole(String token);

    /**
     * Validates if a token has the correct format
     * @param token The token to validate
     * @return true if token is valid, false otherwise
     */
    boolean isValidTokenFormat(String token);
}
