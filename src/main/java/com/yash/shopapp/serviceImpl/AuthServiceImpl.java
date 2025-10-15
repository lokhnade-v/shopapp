package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.models.User;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.request.LoginRequest;
import com.yash.shopapp.response.JwtResponse;
import com.yash.shopapp.service.AuthService;
import com.yash.shopapp.service.UserService;
import com.yash.shopapp.util.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AuthService interface.
 * Provides business logic for authentication operations.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public UserDTO registerUser(User user, List<String> roleNames) {
        logger.info("Registering new user with email: {}", user.getEmail());
        User registeredUser = userService.registerUser(user, roleNames);

        // Convert to DTO
        List<String> roles = registeredUser.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return new UserDTO(
                registeredUser.getId(),
                registeredUser.getFirstName(),
                registeredUser.getLastName(),
                registeredUser.getEmail(),
                roles
        );
    }

    @Override
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        logger.info("Authenticating user with email: {}", loginRequest.getEmail());

        try {
            // Authenticate user using Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            // Get user details from authentication
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            // Get user from repository to get complete details
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found after authentication"));

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .collect(Collectors.toList());

            // Create JWT response
            JwtResponse jwtResponse = new JwtResponse();
            jwtResponse.setToken(jwt);
            jwtResponse.setId(userDetails.getId());
            jwtResponse.setEmail(userDetails.getUsername());
            jwtResponse.setRoles(roles);

            logger.info("User authenticated successfully: {}", loginRequest.getEmail());
            return jwtResponse;

        } catch (Exception e) {
            logger.error("Authentication failed for user: {}", loginRequest.getEmail(), e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }

    @Override
    public UserDTO getCurrentUser(String email) {
        logger.debug("Fetching current user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return new UserDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                roles
        );
    }
}