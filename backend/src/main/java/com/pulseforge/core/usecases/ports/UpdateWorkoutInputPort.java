package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.Workout;

import java.util.List;
import java.util.UUID;

public interface UpdateWorkoutInputPort {
    Workout execute(UpdateWorkoutCommand command);

    record UpdateWorkoutCommand(
            UUID userId,
            UUID id,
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
