package com.zoomclone.auth.service;

import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RefreshTokenRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.AuthResponse;
import com.zoomclone.auth.dto.response.UserProfileResponse;

import java.util.UUID;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(String refreshToken);
    UserProfileResponse getProfile(UUID userId);
}
