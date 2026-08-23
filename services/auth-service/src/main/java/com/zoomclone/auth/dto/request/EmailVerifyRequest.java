package com.zoomclone.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailVerifyRequest(
        @NotBlank(message = "email not blank")
        @Email(message = "email invalid")
        String email,

        @NotBlank(message = "verificationCode can not blank")
        String verificationCode
) {
    public EmailVerifyRequest {
        email = email.trim();
        verificationCode = verificationCode.trim();
    }
}
