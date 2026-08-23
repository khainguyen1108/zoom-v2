package com.zoomclone.common.web.exception;

import com.zoomclone.common.web.constant.AppConstants;
import com.zoomclone.common.web.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        String requestId = (String) request.getAttribute(AppConstants.REQUEST_ID);

        return ResponseEntity
                .status(ex.getErrorCode().getHttpStatus())
                .body(
                        ApiErrorResponse.of(
                                ex.getErrorCode().getCode(),
                                ex.getErrorCode().getMessage(),
                                requestId
                        )
                );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleException(Exception ex, HttpServletRequest request) {
        String requestId = (String) request.getAttribute(AppConstants.REQUEST_ID);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ApiErrorResponse.of(
                                CommonErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                                ex.getMessage(),
                                requestId
                        )
                );
    }
}
