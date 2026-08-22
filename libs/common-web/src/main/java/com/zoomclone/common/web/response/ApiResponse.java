package com.zoomclone.common.web.response;

public record ApiResponse <T>(
        boolean success,
        T data,
        ResponseMetadata metadata
){
    public static <T> ApiResponse<T> success(T data, String requestId) {
        return new ApiResponse<>(true, data, new ResponseMetadata(requestId));
    }

    public static <T> ApiResponse<T> success(String requestId) {
        return new ApiResponse<>(true, null, new ResponseMetadata(requestId));
    }
}
