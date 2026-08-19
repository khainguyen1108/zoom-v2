package com.zoomclone.common.web.pagination;

import java.util.List;

public record PageResponse<T> (
        List<T> data,
        PageMetadata metadata
) { }
