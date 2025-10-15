package com.yash.shopapp.service;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.models.User;
import com.yash.shopapp.request.LoginRequest;
import com.yash.shopapp.response.JwtResponse;

import java.util.List;

/**
 * Service interface for authentication operations.
 * Handles user registration, login, and token generation.
 */
public interface AuthService {

    UserDTO registerUser(User user, List<String> roleNames);

    JwtResponse authenticateUser(LoginRequest loginRequest);

    UserDTO getCurrentUser(String email);
}