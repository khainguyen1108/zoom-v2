package com.zoomclone.auth.service;

import com.zoomclone.auth.dto.request.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    void signup(RegisterRequest request);
}
