package com.zoomclone.auth.exception;

import com.zoomclone.common.web.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {
    EMAIL_ALREADY_EXISTS("AUTH_EMAIL_ALREADY_EXISTS", "Email này đã được đăng ký", HttpStatus.CONFLICT),
    USER_NOT_FOUND("AUTH_USER_NOT_FOUND", "Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "Email hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED("AUTH_ACCOUNT_LOCKED", "Tài khoản của bạn đã bị khóa", HttpStatus.FORBIDDEN),
    REFRESH_TOKEN_INVALID("AUTH_REFRESH_TOKEN_INVALID", "Refresh token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_REVOKED("AUTH_REFRESH_TOKEN_REVOKED", "Refresh token đã bị thu hồi", HttpStatus.UNAUTHORIZED);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
