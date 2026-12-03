package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.infrastructure.delivery.dto.CreateWorkoutRequest.ExerciseSetRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record LogWorkoutSessionRequest(
        UUID workoutId,

        @NotBlank(message = "Workout name is required")
        @Size(max = 100, message = "Workout name must not exceed 100 characters")
        String workoutName,

        @Positive(message = "Session duration must be greater than zero")
        int durationSeconds,

        @NotEmpty(message = "Completed session must contain at least one exercise set")
        @Valid
        List<@NotNull(message = "Set item must not be null") ExerciseSetRequest> sets
) {}
