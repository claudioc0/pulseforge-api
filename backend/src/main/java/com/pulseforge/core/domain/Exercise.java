package com.pulseforge.core.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Domain entity representing a catalog exercise categorized by muscle group and equipment.
 */
public record Exercise(
        UUID id,
        String name,
        MuscleGroup muscleGroup,
        Equipment equipment
) {
    public Exercise {
        Objects.requireNonNull(id, "id must not be null");
        if (name == null || name.isBlank()) {
            throw new WorkoutValidationException("Exercise name must not be blank");
        }
        if (name.trim().length() > 100) {
            throw new WorkoutValidationException("Exercise name must not exceed 100 characters");
        }
        Objects.requireNonNull(muscleGroup, "muscleGroup must not be null");
        Objects.requireNonNull(equipment, "equipment must not be null");
        name = name.trim();
    }

    public static Exercise create(String name, MuscleGroup muscleGroup, Equipment equipment) {
        return new Exercise(UUID.randomUUID(), name, muscleGroup, equipment);
    }
}
