package com.example.leave_management_system.Services;

import com.example.leave_management_system.DTO.UserRegistrationDto;
import com.example.leave_management_system.Entities.User;

import java.util.Optional;

/**
 * Interface for User Management Service.
 * Handles all user-related operations (CRUD, profile management).
 * Following Single Responsibility Principle - separate from authentication.
 */
public interface IUserService {

    /**
     * Creates a new user in the system
     * @param registrationDto User registration data
     * @return The created User entity
     * @throws IllegalStateException if username already exists
     */
    User createUser(UserRegistrationDto registrationDto);

    /**
     * Finds a user by their ID
     * @param id User ID
     * @return Optional containing the user if found
     */
    Optional<User> getUserById(Long id);

    /**
     * Finds a user by their username/email
     * @param username Username/email to search for
     * @return Optional containing the user if found
     */
    Optional<User> getUserByUsername(String username);

    /**
     * Updates user information
     * @param id User ID
     * @param user Updated user data
     * @return Updated user
     */
    User updateUser(Long id, User user);

    /**
     * Deletes a user from the system
     * @param id User ID
     */
    void deleteUser(Long id);
}
