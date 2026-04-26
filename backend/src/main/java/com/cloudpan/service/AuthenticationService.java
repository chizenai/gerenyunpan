package com.cloudpan.service;

import com.cloudpan.dto.AuthResponse;
import com.cloudpan.dto.LoginRequest;
import com.cloudpan.dto.RegisterRequest;
import com.cloudpan.dto.UserDTO;
import com.cloudpan.entity.User;

public interface AuthenticationService {
    AuthResponse register(RegisterRequest request);
    
    AuthResponse login(LoginRequest request);
    
    UserDTO getCurrentUser(User user);
}