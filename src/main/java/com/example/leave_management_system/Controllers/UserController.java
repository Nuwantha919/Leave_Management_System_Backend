package com.example.leave_management_system.Controllers;

import com.example.leave_management_system.DTO.UserRegistrationDto;
import com.example.leave_management_system.DTO.UserResponseDto;
import com.example.leave_management_system.Entities.User;
import com.example.leave_management_system.Services.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for user management endpoints.
 * Depends on IUserService interface (Dependency Inversion Principle).
 * Separated from authentication concerns.
 * 
 * SECURITY: Returns UserResponseDto instead of User entity to prevent
 * exposure of sensitive data (password hashes, internal IDs, etc.)
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    /**
     * Register a new user.
     * 
     * @param registrationDto User registration data
     * @return UserResponseDto with safe user data (NO password!)
     */
    @PostMapping
    public ResponseEntity<UserResponseDto> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        User newUser = userService.createUser(registrationDto);
        
        // Convert entity to DTO - removes password and sensitive data
        UserResponseDto response = UserResponseDto.fromUser(newUser, "User registered successfully");
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}