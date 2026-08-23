package com.zoomclone.auth.controller;

import com.zoomclone.auth.dto.request.EmailSendRequest;
import com.zoomclone.auth.dto.request.EmailVerifyRequest;
import com.zoomclone.auth.dto.request.LoginRequest;
import com.zoomclone.auth.dto.request.RegisterRequest;
import com.zoomclone.auth.dto.response.UserInfoResponse;
import com.zoomclone.auth.service.AuthService;
import com.zoomclone.auth.service.EmailVerificationService;
import com.zoomclone.common.web.constant.AppConstants;
import com.zoomclone.common.web.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;


    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserInfoResponse>> signup(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        String requestId = (String) httpRequest.getAttribute(AppConstants.REQUEST_ID);
        UserInfoResponse userInfoResponse = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(userInfoResponse, requestId));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserInfoResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String requestId = (String) httpRequest.getAttribute(AppConstants.REQUEST_ID);
        UserInfoResponse userInfo = authService.login(request, httpRequest, httpResponse);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(userInfo, requestId));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshTokens(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        authService.refreshTokens(httpRequest, httpResponse);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        authService.logout(httpRequest, httpResponse);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getMe(HttpServletRequest httpRequest) {
        UserInfoResponse response = authService.getMyUserInfo(httpRequest);

        return ResponseEntity.ok().body(ApiResponse.success(response));
    }

    @PostMapping("/email/verification")
    public ResponseEntity<?> sendVerificationEmail(@Valid @RequestBody EmailSendRequest request) {
        emailVerificationService.sendVerificationEmail(request.email());

        return ResponseEntity.ok().build();
    }

    @PutMapping("/email/verification")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody EmailVerifyRequest emailVerifyRequest){
        emailVerificationService.verifyEmail(emailVerifyRequest.email(), emailVerifyRequest.verificationCode());
        return ResponseEntity.ok().build();
    }
}
