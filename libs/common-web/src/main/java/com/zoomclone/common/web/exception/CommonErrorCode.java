package com.zoomclone.common.web.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {
    // 400 - Bad Request
    VALIDATION_FAILED("VALIDATION_FAILED", "Input validation failed.", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST_FORMAT("INVALID_REQUEST_FORMAT", "Invalid request format.", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_PARAMETER("MISSING_REQUIRED_PARAMETER", "Required parameter is missing.", HttpStatus.BAD_REQUEST),

    // 401 - Unauthorized
    UNAUTHORIZED("UNAUTHORIZED", "Authentication is required.", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN("INVALID_TOKEN", "Invalid token.", HttpStatus.UNAUTHORIZED),
    EXPIRED_TOKEN("EXPIRED_TOKEN", "Token has expired.", HttpStatus.UNAUTHORIZED),
    MALFORMED_TOKEN("MALFORMED_TOKEN", "Malformed token.", HttpStatus.UNAUTHORIZED),
    TOKEN_NOT_FOUND("TOKEN_NOT_FOUND", "Token not found.", HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN_TYPE("INVALID_TOKEN_TYPE", "Invalid token type.", HttpStatus.UNAUTHORIZED),
    REVOKED_TOKEN("REVOKED_TOKEN", "Token has already been revoked.", HttpStatus.UNAUTHORIZED),

    // 403 - Forbidden
    ACCESS_DENIED("ACCESS_DENIED", "Access denied.", HttpStatus.FORBIDDEN),
    INSUFFICIENT_PERMISSION("INSUFFICIENT_PERMISSION", "Insufficient permissions.", HttpStatus.FORBIDDEN),

    // 404 - Not Found
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "The requested resource was not found.", HttpStatus.NOT_FOUND),

    // 405 - Method Not Allowed
    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED", "HTTP method is not allowed.", HttpStatus.METHOD_NOT_ALLOWED),

    // 409 - Conflict
    RESOURCE_CONFLICT("RESOURCE_CONFLICT", "Resource conflict occurred.", HttpStatus.CONFLICT),
    DUPLICATE_RESOURCE("DUPLICATE_RESOURCE", "Duplicate resource.", HttpStatus.CONFLICT),

    // 429 - Too Many Requests
    TOO_MANY_REQUESTS("TOO_MANY_REQUESTS", "Too many requests. Please try again later.", HttpStatus.TOO_MANY_REQUESTS),

    // 500 - Internal Server Error
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "A temporary error has occurred. Please try again later.", HttpStatus.INTERNAL_SERVER_ERROR),
    DATABASE_ERROR("DATABASE_ERROR", "A database error has occurred.", HttpStatus.INTERNAL_SERVER_ERROR),
    EXTERNAL_API_ERROR("EXTERNAL_API_ERROR", "An error occurred while communicating with an external service.", HttpStatus.INTERNAL_SERVER_ERROR),
    LICENSE_SERVER_ERROR("LICENSE_SERVER_ERROR", "An error occurred while communicating with the license server.", HttpStatus.INTERNAL_SERVER_ERROR),
    EXCEL_EXPORT_ERROR("EXCEL_EXPORT_ERROR", "An error occurred while exporting Excel data.", HttpStatus.INTERNAL_SERVER_ERROR),

    // 502 - Bad Gateway
    BAD_GATEWAY("BAD_GATEWAY", "The external service is not responding.", HttpStatus.BAD_GATEWAY),

    // 503 - Service Unavailable
    SERVICE_UNAVAILABLE("SERVICE_UNAVAILABLE", "The service is temporarily unavailable.", HttpStatus.SERVICE_UNAVAILABLE);


    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}