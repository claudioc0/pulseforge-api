package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.Workout;

import java.util.List;
import java.util.UUID;

public interface CreateWorkoutInputPort {
    Workout execute(CreateWorkoutCommand command);

    record CreateWorkoutCommand(
            UUID userId,
            String name,
            String description,
            List<ExerciseSetCommand> sets
    ) {
        public record ExerciseSetCommand(
                String exerciseName,
                int repetitions,
                double weightKg,
                int restSeconds
        ) {}
    }
}
