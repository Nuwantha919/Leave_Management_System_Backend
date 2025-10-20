package com.example.leave_management_system.Services;

import com.example.leave_management_system.Entities.User;
import org.springframework.stereotype.Service;

/**
 * Implementation of ITokenService.
 * Handles token generation and parsing using a simple session-flag format.
 * Future enhancement: Can be replaced with JWT implementation.
 */
@Service
public class TokenService implements ITokenService {

    private static final String TOKEN_PREFIX = "SESSION_FLAG_";
    private static final String TOKEN_SEPARATOR = "_";

    @Override
    public String generateToken(User user) {
        // Format: SESSION_FLAG_ROLE_USERNAME
        // Example: SESSION_FLAG_ADMIN_john@example.com
        return String.format("%s%s%s%s",
                TOKEN_PREFIX,
                user.getRole().toUpperCase(),
                TOKEN_SEPARATOR,
                user.getUsername()
        );
    }

    @Override
    public String extractUsername(String token) {
        if (!isValidTokenFormat(token)) {
            throw new IllegalArgumentException("Invalid token format");
        }

        // Remove prefix and split
        String tokenContent = token.replace(TOKEN_PREFIX, "");
        String[] parts = tokenContent.split(TOKEN_SEPARATOR, 2);

        if (parts.length == 2) {
            return parts[1]; // Username is the second part
        }

        throw new IllegalArgumentException("Unable to extract username from token");
    }

    @Override
    public String extractRole(String token) {
        if (!isValidTokenFormat(token)) {
            throw new IllegalArgumentException("Invalid token format");
        }

        // Remove prefix and split
        String tokenContent = token.replace(TOKEN_PREFIX, "");
        String[] parts = tokenContent.split(TOKEN_SEPARATOR, 2);

        if (parts.length == 2) {
            return parts[0]; // Role is the first part
        }

        throw new IllegalArgumentException("Unable to extract role from token");
    }

    @Override
    public boolean isValidTokenFormat(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }

        // Check if token starts with prefix
        if (!token.startsWith(TOKEN_PREFIX)) {
            return false;
        }

        // Remove prefix and check if it has the expected format
        String tokenContent = token.replace(TOKEN_PREFIX, "");
        String[] parts = tokenContent.split(TOKEN_SEPARATOR, 2);

        // Should have exactly 2 parts: ROLE and USERNAME
        return parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty();
    }
}
