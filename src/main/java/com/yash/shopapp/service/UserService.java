package com.yash.shopapp.service;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.models.User;
import com.yash.shopapp.request.LoginRequest;

import java.util.List;

/**
 * Service interface for user management operations.
 * Handles user registration, authentication, and profile management.
 */
public interface UserService {

    User registerUser(User user, List<String> roleNames);

    UserDTO authenticateUser(LoginRequest loginRequest); // Make sure this method exists

    UserDTO getUserProfile(Long userId);

    List<UserDTO> getAllUsers();

    UserDTO updateUser(Long userId, User userDetails);

    void deleteUser(Long userId);

    User getUserById(Long userId);
}