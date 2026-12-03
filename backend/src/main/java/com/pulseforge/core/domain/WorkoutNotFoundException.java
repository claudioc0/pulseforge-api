package com.pulseforge.core.domain;

import java.util.UUID;

public class WorkoutNotFoundException extends RuntimeException {

    private final UUID workoutId;

    public WorkoutNotFoundException(UUID workoutId) {
        super("Workout not found with id: " + workoutId);
        this.workoutId = workoutId;
    }

    public UUID getWorkoutId() {
        return workoutId;
    }
}
