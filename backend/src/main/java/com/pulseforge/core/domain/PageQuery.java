package com.pulseforge.core.domain;

/**
 * Framework-agnostic pagination query value object.
 */
public record PageQuery(int page, int size) {
    public PageQuery {
        if (page < 0) {
            throw new WorkoutValidationException("Page index must not be negative");
        }
        if (size <= 0 || size > 100) {
            throw new WorkoutValidationException("Page size must be between 1 and 100");
        }
    }
}
