package com.yash.shopapp.serviceImpl;

import com.yash.shopapp.dto.AuthRequest;
import com.yash.shopapp.dto.AuthResponse;
import com.yash.shopapp.dto.UserDto;
import com.yash.shopapp.entity.User;
import com.yash.shopapp.exception.ResourceAlreadyExistsException;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.util.JwtUtil;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

/**
 * Auth service implementation handling register and login.
 */
@Service
public class AuthServiceImpl implements com.yash.shopapp.service.AuthService {

    private final UserRepository userRepository;
    private final com.yash.shopapp.service.UserService userService;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(UserRepository userRepository, com.yash.shopapp.service.UserService userService,
                           JwtUtil jwtUtil, ModelMapper modelMapper, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.modelMapper = modelMapper;
        this.authenticationManager = authenticationManager;
    }

    @Override
    public AuthResponse register(UserDto userDto) {
        userRepository.findByEmail(userDto.getEmail()).ifPresent(u -> { throw new ResourceAlreadyExistsException("User already exists"); });
        User user = modelMapper.map(userDto, User.class);
        User saved = userService.saveUser(user);
        String token = jwtUtil.generateToken(saved.getEmail());
        return AuthResponse.builder().email(saved.getEmail()).token(token).build();
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException ex) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtUtil.generateToken(request.getEmail());
        return AuthResponse.builder().email(request.getEmail()).token(token).build();
    }
}
