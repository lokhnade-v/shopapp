package com.yash.shopapp.controller;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.models.User;
import com.yash.shopapp.request.LoginRequest;
import com.yash.shopapp.response.ApiResponse;
import com.yash.shopapp.response.JwtResponse;
import com.yash.shopapp.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Arrays;

/**
 * REST controller for authentication operations.
 * Handles user registration and login.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Authenticate user and return JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        logger.info("Login attempt for user: {}", loginRequest.getEmail());

        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);

        logger.info("User logged in successfully: {}", loginRequest.getEmail());
        return ResponseEntity.ok(ApiResponse.success(jwtResponse, "Login successful"));
    }

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO>> registerUser(@Valid @RequestBody User user) {
        logger.info("Registration request for user: {}", user.getEmail());

        UserDTO registeredUser = authService.registerUser(user, Arrays.asList("ROLE_USER"));

        logger.info("User registered successfully: {}", user.getEmail());
        return ResponseEntity.ok(ApiResponse.success(registeredUser, "User registered successfully"));
    }

    /**
     * Register a new admin user
     */
    @PostMapping("/register-admin")
    public ResponseEntity<ApiResponse<UserDTO>> registerAdmin(@Valid @RequestBody User user) {
        logger.info("Admin registration request for user: {}", user.getEmail());

        UserDTO registeredUser = authService.registerUser(user, Arrays.asList("ROLE_ADMIN"));

        logger.info("Admin registered successfully: {}", user.getEmail());
        return ResponseEntity.ok(ApiResponse.success(registeredUser, "Admin registered successfully"));
    }

    /**
     * Get current user profile
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser(@RequestHeader("email") String email) {
        logger.info("Fetching current user profile for: {}", email);

        UserDTO currentUser = authService.getCurrentUser(email);

        return ResponseEntity.ok(ApiResponse.success(currentUser, "Current user retrieved successfully"));
    }
}