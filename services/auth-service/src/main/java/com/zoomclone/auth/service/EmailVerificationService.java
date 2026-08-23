package com.zoomclone.auth.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public interface EmailVerificationService {
    void sendVerificationEmail(String email);

    void verifyEmail(String email, String verificationCode);

    boolean isEmailVerified(String email);
}
