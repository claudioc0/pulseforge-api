package com.pulseforge.core.domain;

import java.util.List;
import java.util.Objects;

/**
 * Framework-agnostic paginated result container.
 * Prevents Spring Data's Page interface from leaking into the core layer.
 */
public record PageResult<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public PageResult {
        Objects.requireNonNull(items, "items must not be null");
        items = List.copyOf(items);
    }
}
