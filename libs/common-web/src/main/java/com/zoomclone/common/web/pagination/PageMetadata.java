package com.zoomclone.common.web.pagination;
import org.springframework.data.domain.Page;

public record PageMetadata(
        int totalPages,
        int currentPage,
        long pageSize,
        long totalItems
) {
    public static PageMetadata from(Page<?> page) {
        return new PageMetadata(
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements()
        );
    }
}
