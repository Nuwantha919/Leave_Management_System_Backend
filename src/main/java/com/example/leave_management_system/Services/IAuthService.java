package com.example.leave_management_system.Services;

import com.example.leave_management_system.DTO.LoginRequest;
import com.example.leave_management_system.Entities.User;

import java.util.Optional;

/**
 * Interface for Authentication Service.
 * Handles ONLY authentication operations.
 * Following Single Responsibility Principle - separated from user management.
 */
public interface IAuthService {

    /**
     * Authenticates a user based on login credentials
     * @param request LoginRequest containing username and password
     * @return Optional containing authenticated User if credentials are valid
     */
    Optional<User> authenticate(LoginRequest request);
}
