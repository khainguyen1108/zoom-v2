package com.zoomclone.common.web.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtils {

    public static Pageable withDefaultSort(Pageable pageable, String defaultField, Sort.Direction defaultDirection) {
        Sort sort = pageable.getSort().isSorted()
                ? ensureTieBreakerIfCreatedAt(pageable.getSort())
                : Sort.by(defaultDirection, defaultField).and(Sort.by(Sort.Direction.DESC, "id"));

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }

    public static Pageable withDefaultSort(Pageable pageable) {
        return withDefaultSort(pageable, "createdAt", Sort.Direction.DESC);
    }

    private static Sort ensureTieBreakerIfCreatedAt(Sort sort) {
        boolean sortsByCreatedAt = sort.stream()
                .anyMatch(order -> order.getProperty().equals("createdAt"));

        if (!sortsByCreatedAt) {
            return sort;
        }

        boolean hasId = sort.stream().anyMatch(order -> order.getProperty().equals("id"));
        return hasId ? sort : sort.and(Sort.by(Sort.Direction.DESC, "id"));
    }
}
