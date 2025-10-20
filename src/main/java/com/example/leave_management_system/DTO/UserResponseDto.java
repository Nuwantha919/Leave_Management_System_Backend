package com.example.leave_management_system.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for User responses.
 * 
 * This DTO is used to safely return user data to clients WITHOUT exposing:
 * - Password hashes (security risk)
 * - Internal database IDs (information disclosure)
 * - Related entities like leaves (privacy & performance)
 * 
 * Following the DTO pattern prevents accidental exposure of sensitive data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    
    /**
     * User's email/username (safe to expose as it's used for login)
     */
    private String username;
    
    /**
     * User's role (ADMIN or USER)
     */
    private String role;
    
    /**
     * Maximum number of leaves allowed per year
     */
    private int maximumLeaveCount;
    
    /**
     * Optional: Include a success message for registration responses
     */
    private String message;
    
    /**
     * Factory method to create UserResponseDto from User entity
     * 
     * @param user The User entity to convert
     * @return UserResponseDto with safe fields only
     */
    public static UserResponseDto fromUser(com.example.leave_management_system.Entities.User user) {
        return UserResponseDto.builder()
                .username(user.getUsername())
                .role(user.getRole())
                .maximumLeaveCount(user.getMaximumLeaveCount())
                .build();
    }
    
    /**
     * Factory method with custom message (for registration success)
     * 
     * @param user The User entity to convert
     * @param message Success message
     * @return UserResponseDto with message
     */
    public static UserResponseDto fromUser(com.example.leave_management_system.Entities.User user, String message) {
        return UserResponseDto.builder()
                .username(user.getUsername())
                .role(user.getRole())
                .maximumLeaveCount(user.getMaximumLeaveCount())
                .message(message)
                .build();
    }
}
