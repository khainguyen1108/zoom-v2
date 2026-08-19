package com.zoomclone.common.web.pagination;

public record PageMetadata(
        int totalPages,
        int currentPage,
        long pageSize,
        long totalItems
) {}
