package com.nonan.feature.auth.service;

import com.nonan.feature.auth.dto.AuthResponse;
import com.nonan.feature.auth.dto.LoginRequest;
import com.nonan.feature.auth.dto.RegisterRequest;
import com.nonan.feature.auth.dto.TokenRefreshRequest;

import java.util.UUID;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(TokenRefreshRequest request);
    void logout(UUID userId);
}
