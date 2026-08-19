package com.zoomclone.common.web.response;

public record ApiErrorResponse(
        boolean success,
        ApiError error,
        String requestId
) {
    public static ApiErrorResponse of(String code, String message, String requestId) {
        return new ApiErrorResponse(false, new ApiError(code, message, requestId), requestId);
    }

    public record ApiError(
        String code,
        String message,
        String requestId
    ) {}
}
