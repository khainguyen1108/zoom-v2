package com.zoomclone.common.web.response;

public record ApiErrorResponse(
        boolean success,
        ApiError error,
        ResponseMetadata metadata
) {
    public static ApiErrorResponse of(String code, String message, String requestId) {
        return new ApiErrorResponse(false, new ApiError(code, message),  new ResponseMetadata(requestId));
    }

    public record ApiError(
        String code,
        String message
    ) {}
}
