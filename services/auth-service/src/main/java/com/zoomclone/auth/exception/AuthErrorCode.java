package com.zoomclone.auth.exception;

import com.zoomclone.common.web.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {
    EMAIL_ALREADY_EXISTS("AUTH0001", "Email này đã được đăng ký", HttpStatus.CONFLICT),
    USER_NOT_FOUND("AUTH0002", "Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    INVALID_CREDENTIALS("AUTH0003", "Email hoặc mật khẩu không chính xác", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED("AUTH0004", "Tài khoản của bạn đã bị khóa", HttpStatus.FORBIDDEN),
    VERIFICATION_ATTEMPTS_EXCEEDED("AUTH00010", "verification attempts exceeded", HttpStatus.TOO_MANY_REQUESTS),
    REFRESH_TOKEN_INVALID("AUTH0005", "Refresh token không hợp lệ hoặc đã hết hạn", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_REVOKED("AUTH0006", "Refresh token đã bị thu hồi", HttpStatus.UNAUTHORIZED),
    DEFAULT_ROLE_NOTFOUND("AUTH0007", "Default role not found", HttpStatus.NOT_FOUND),
    ACCOUNT_STATUS_INVALID("AUTH0008", "account status invalid", HttpStatus.BAD_REQUEST),
    ACCOUNT_DEACTIVE("AUTH0009", "account deactive" , HttpStatus.BAD_REQUEST),
    VERIFICATION_CODE_EXPIRED("AUTH00011","verification code expired" ,HttpStatus.BAD_REQUEST),
    INVALID_VERIFICATION_CODE("AUTH00012","invalid verification code" ,HttpStatus.BAD_REQUEST),
    EMAIL_NOT_VERIFIED("AUTH00013","email not verified" ,HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
