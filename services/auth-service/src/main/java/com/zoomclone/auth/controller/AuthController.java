package com.zoomclone.auth.controller;

import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RefreshTokenRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.AuthResponse;
import com.zoomclone.auth.dto.response.UserProfileResponse;
import com.zoomclone.auth.service.AuthService;
import com.zoomclone.common.security.context.SecurityUtils;
import com.zoomclone.common.web.constant.AppConstants;
import com.zoomclone.common.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest servletRequest
    ) {
        String requestId = (String) servletRequest.getAttribute(AppConstants.REQUEST_ID);
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response, requestId));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        String requestId = (String) servletRequest.getAttribute(AppConstants.REQUEST_ID);
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, requestId));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest servletRequest
    ) {
        String requestId = (String) servletRequest.getAttribute(AppConstants.REQUEST_ID);
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response, requestId));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest servletRequest
    ) {
        String requestId = (String) servletRequest.getAttribute(AppConstants.REQUEST_ID);
        if (request != null) {
            authService.logout(request.getRefreshToken());
        }
        return ResponseEntity.ok(ApiResponse.success(null, requestId));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUser(
            HttpServletRequest servletRequest
    ) {
        String requestId = (String) servletRequest.getAttribute(AppConstants.REQUEST_ID);
        UUID userId = SecurityUtils.getCurrentUserId();
        UserProfileResponse profile = authService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile, requestId));
    }
}
