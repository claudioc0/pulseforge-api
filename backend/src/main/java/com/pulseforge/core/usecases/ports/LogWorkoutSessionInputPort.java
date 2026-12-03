package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.PersonalRecord;
import com.pulseforge.core.domain.WorkoutSession;

import java.util.List;
import java.util.UUID;

public interface LogWorkoutSessionInputPort {

    LoggedSessionResult execute(LogSessionCommand command);

    record LogSessionCommand(
            UUID userId,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            List<CompletedSetCommand> sets
    ) {
        public record CompletedSetCommand(
                String exerciseName,
                int repetitions,
                double weightKg,
                int restSeconds
        ) {}
    }

    record LoggedSessionResult(
            WorkoutSession session,
            List<PersonalRecord> personalRecords
    ) {}
}
