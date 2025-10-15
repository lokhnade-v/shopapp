package com.yash.shopapp.controller;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.models.User;
import com.yash.shopapp.response.ApiResponse;
import com.yash.shopapp.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST controller for user management operations.
 * Handles user profile management and administration.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * Get user profile
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> getUserProfile(@RequestHeader("userId") Long userId) {
        logger.info("Fetching profile for user ID: {}", userId);
        UserDTO user = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User profile retrieved successfully"));
    }

    /**
     * Update user profile
     */
    @PutMapping("/profile")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> updateUserProfile(
            @RequestHeader("userId") Long userId,
            @Valid @RequestBody User userDetails) {
        logger.info("Updating profile for user ID: {}", userId);
        UserDTO updatedUser = userService.updateUser(userId, userDetails);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "User profile updated successfully"));
    }

    /**
     * Get all users (Admin only)
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        logger.info("Fetching all users (Admin)");
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    /**
     * Get user by ID (Admin only)
     */
    @GetMapping("/admin/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long userId) {
        logger.info("Fetching user with ID: {} (Admin)", userId);
        UserDTO user = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    /**
     * Delete user (Admin only)
     */
    @DeleteMapping("/admin/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        logger.info("Deleting user with ID: {} (Admin)", userId);
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
    }
}