package com.cloudpan.controller;

import com.cloudpan.common.Result;
import com.cloudpan.dto.AuthResponse;
import com.cloudpan.dto.LoginRequest;
import com.cloudpan.dto.RegisterRequest;
import com.cloudpan.dto.UserDTO;
import com.cloudpan.entity.User;
import com.cloudpan.service.AuthenticationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthenticationService authenticationService;
    
    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
    
    @PostMapping("/register")
    public Result<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse response = authenticationService.register(request);
        return Result.success(response);
    }
    
    @PostMapping("/login")
    public Result<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = authenticationService.login(request);
        return Result.success(response);
    }
    
    @GetMapping("/me")
    public Result<UserDTO> getCurrentUser(@AuthenticationPrincipal User user) {
        UserDTO userDTO = authenticationService.getCurrentUser(user);
        return Result.success(userDTO);
    }
}