package com.example.leave_management_system.Controllers;

import com.example.leave_management_system.DTO.UserRegistrationDto;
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
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @PostMapping
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        User newUser = userService.createUser(registrationDto);
        return new ResponseEntity<>(newUser, HttpStatus.CREATED);
    }
}