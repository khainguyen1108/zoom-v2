package com.zoomclone.common.web.pagination;

import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public record PageResponse<T> (
        List<T> data,
        PageMetadata metadata
) {
    public static <E, D> PageResponse<D> of(Page<E> page, Function<E, D> mapper) {
        if (page == null) {
            return new PageResponse<>(Collections.emptyList(), new PageMetadata(0,0,0,0));
        }
        List<D> list = page.getContent().stream()
                .map(mapper)
                .toList();
        return new PageResponse<>(list, PageMetadata.from(page));
    }

    public static <T> PageResponse<T> of(Page<T> page) {
        if (page == null) {
            return new PageResponse<>(Collections.emptyList(), new PageMetadata(0, 0, 0, 0));
        }
        return new PageResponse<>(page.getContent(), PageMetadata.from(page));
    }
}
