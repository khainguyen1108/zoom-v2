package com.zoomclone.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailSendRequest(
        @NotBlank(message = "email not blank")
        @Email(message = "format email invalid")
        String email
) {
    public EmailSendRequest {
        email = email.trim();
    }
}
