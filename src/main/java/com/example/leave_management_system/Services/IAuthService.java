package com.example.leave_management_system.Services;

import com.example.leave_management_system.DTO.LoginRequest;
import com.example.leave_management_system.DTO.UserRegistrationDto;
import com.example.leave_management_system.Entities.User;

import java.util.Optional;

/**
 * Interface for Authentication Service.
 * Defines contract for authentication and user management operations.
 * Following Dependency Inversion Principle - depend on abstractions, not concretions.
 */
public interface IAuthService {

    /**
     * Authenticates a user based on login credentials
     * @param request LoginRequest containing username and password
     * @return Optional containing authenticated User if credentials are valid
     */
    Optional<User> authenticate(LoginRequest request);

    /**
     * Creates a new user in the system
     * @param registrationDto User registration data
     * @return The created User entity
     * @throws IllegalStateException if username already exists
     */
    User createUser(UserRegistrationDto registrationDto);

    /**
     * Calculates the total number of leave days taken by a user
     * @param user The user to calculate leaves for
     * @return Total days of approved leaves taken
     */
    long calculateLeavesTaken(User user);
}
