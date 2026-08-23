package com.zoomclone.auth.service;

import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.UserInfoResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    UserInfoResponse signup(RegisterRequest request);

    UserInfoResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    void refreshTokens(HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    void logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    UserInfoResponse getMyUserInfo(HttpServletRequest httpRequest);
}
