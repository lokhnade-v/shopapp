package com.yash.shopapp.service;

import com.yash.shopapp.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    User findByEmail(String email);
    User saveUser(User user);
}
