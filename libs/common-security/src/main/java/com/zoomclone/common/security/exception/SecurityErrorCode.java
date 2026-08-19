package com.zoomclone.common.security.exception;

import com.zoomclone.common.web.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SecurityErrorCode implements ErrorCode {
    UNAUTHORIZED("AUTH_UNAUTHORIZED", "Xác thực không thành công hoặc token không hợp lệ", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("AUTH_FORBIDDEN", "Bạn không có quyền thực hiện hành động này", HttpStatus.FORBIDDEN),
    TOKEN_EXPIRED("AUTH_TOKEN_EXPIRED", "Token đã hết hạn", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN("AUTH_INVALID_TOKEN", "Token không hợp lệ hoặc đã bị thay đổi", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "Email hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
