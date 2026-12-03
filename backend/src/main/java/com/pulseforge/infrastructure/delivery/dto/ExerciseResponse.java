package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.core.domain.Equipment;
import com.pulseforge.core.domain.Exercise;
import com.pulseforge.core.domain.MuscleGroup;

import java.util.UUID;

public record ExerciseResponse(
        UUID id,
        String name,
        MuscleGroup muscleGroup,
        Equipment equipment
) {
    public static ExerciseResponse from(Exercise exercise) {
        return new ExerciseResponse(
                exercise.id(),
                exercise.name(),
                exercise.muscleGroup(),
                exercise.equipment()
        );
    }
}
