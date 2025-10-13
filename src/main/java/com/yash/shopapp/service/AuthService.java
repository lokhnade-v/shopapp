package com.yash.shopapp.service;

import com.yash.shopapp.dto.AuthRequest;
import com.yash.shopapp.dto.AuthResponse;
import com.yash.shopapp.dto.UserDto;

public interface AuthService {
    AuthResponse register(UserDto userDto);
    AuthResponse login(AuthRequest request);
}
