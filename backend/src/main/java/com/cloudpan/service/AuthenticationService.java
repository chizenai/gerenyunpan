package com.cloudpan.service;

import com.cloudpan.dto.AuthResponse;
import com.cloudpan.dto.LoginRequest;
import com.cloudpan.dto.RegisterRequest;

public interface AuthenticationService {
    AuthResponse register(RegisterRequest request);
    
    AuthResponse login(LoginRequest request);
}