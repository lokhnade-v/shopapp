package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.UserDTO;
import com.yash.shopapp.exception.ResourceAlreadyExistsException;
import com.yash.shopapp.exception.ResourceNotFoundException;
import com.yash.shopapp.models.Role;
import com.yash.shopapp.models.User;
import com.yash.shopapp.repository.RoleRepository;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.request.LoginRequest;
import com.yash.shopapp.service.UserService;
import com.yash.shopapp.enums.RoleName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of UserService interface.
 * Provides business logic for user management operations.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User registerUser(User user, List<String> roleNames) {
        logger.info("Registering new user with email: {}", user.getEmail());

        // Check if user already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            logger.warn("Registration failed: User with email {} already exists", user.getEmail());
            throw new ResourceAlreadyExistsException("User", "email", user.getEmail());
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Assign roles
        List<Role> roles = roleNames.stream()
                .map(roleName -> {
                    try {
                        RoleName roleEnum = RoleName.valueOf(roleName);
                        return roleRepository.findByName(roleEnum)
                                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
                    } catch (IllegalArgumentException e) {
                        throw new ResourceNotFoundException("Role", "name", roleName);
                    }
                })
                .collect(Collectors.toList());

        if (roles.isEmpty()) {
            // Assign default role if no valid roles provided
            Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_USER"));
            roles.add(userRole);
        }

        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", savedUser.getId());
        return savedUser;
    }

    @Override
    public UserDTO authenticateUser(LoginRequest loginRequest) {
        logger.info("Authenticating user with email: {}", loginRequest.getEmail());

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", loginRequest.getEmail()));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            logger.warn("Authentication failed for user: {}", loginRequest.getEmail());
            throw new RuntimeException("Invalid password");
        }

        UserDTO userDTO = convertToDTO(user);
        logger.info("User authenticated successfully: {}", user.getEmail());
        return userDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserProfile(Long userId) {
        logger.debug("Fetching user profile for ID: {}", userId);
        User user = getUserById(userId);
        return convertToDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        logger.debug("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO updateUser(Long userId, User userDetails) {
        logger.info("Updating user with ID: {}", userId);
        User user = getUserById(userId);

        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());

        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully with ID: {}", userId);
        return convertToDTO(updatedUser);
    }

    @Override
    public void deleteUser(Long userId) {
        logger.info("Deleting user with ID: {}", userId);
        User user = getUserById(userId);
        userRepository.delete(user);
        logger.info("User deleted successfully with ID: {}", userId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private UserDTO convertToDTO(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return new UserDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                roleNames
        );
    }
}