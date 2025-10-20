// src/main/java/com/example/leave_management_system/Controllers/AuthController.java

package com.example.leave_management_system.Controllers;

import com.example.leave_management_system.DTO.LoginRequest;
import com.example.leave_management_system.DTO.LoginResponse;
import com.example.leave_management_system.Entities.User;
import com.example.leave_management_system.Services.IAuthService;
import com.example.leave_management_system.Services.ILeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST Controller for authentication endpoints.
 * Depends on IAuthService and ILeaveService interfaces (Dependency Inversion Principle).
 */
@RestController
@RequestMapping("/login")
@CrossOrigin("*")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;
    private final ILeaveService leaveService;

    @PostMapping
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Optional<User> authenticatedUser = authService.authenticate(request);

        if (authenticatedUser.isPresent()) {
            User user = authenticatedUser.get();
            String tokenValue = String.format("SESSION_FLAG_%s_%s", user.getRole().toUpperCase(), user.getUsername());

            // Calculate leave data using LeaveService
            long leavesTaken = leaveService.calculateLeavesTaken(user);
            long leaveBalance = user.getMaximumLeaveCount() - leavesTaken;

            LoginResponse response = LoginResponse.builder()
                    .token(tokenValue)
                    .username(user.getUsername())
                    .role(user.getRole())
                    .message("Login successful!")
                    .userId(user.getId())
                    .maximumLeaveCount(user.getMaximumLeaveCount())
                    .leavesTaken(leavesTaken)
                    .leaveBalance(leaveBalance)
                    .build();

            return ResponseEntity.ok(response);
        } else {
            LoginResponse errorResponse = LoginResponse.builder()
                    .message("Invalid username or password.")
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
}