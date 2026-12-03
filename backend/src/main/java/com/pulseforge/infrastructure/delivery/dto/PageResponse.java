package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.core.domain.PageResult;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <D, R> PageResponse<R> from(PageResult<D> pageResult, Function<D, R> mapper) {
        List<R> mapped = pageResult.items().stream().map(mapper).toList();
        return new PageResponse<>(
                mapped,
                pageResult.page(),
                pageResult.size(),
                pageResult.totalElements(),
                pageResult.totalPages()
        );
    }
}
