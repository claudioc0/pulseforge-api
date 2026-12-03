package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.core.domain.PersonalRecord;
import com.pulseforge.core.domain.WorkoutSession;
import com.pulseforge.core.usecases.ports.LogWorkoutSessionInputPort.LoggedSessionResult;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LoggedSessionResponse(
        UUID id,
        UUID workoutId,
        String workoutName,
        int durationSeconds,
        double totalVolumeKg,
        Instant completedAt,
        List<PersonalRecordResponse> personalRecords
) {
    public static LoggedSessionResponse from(LoggedSessionResult result) {
        WorkoutSession s = result.session();
        List<PersonalRecordResponse> prs = result.personalRecords().stream()
                .map(PersonalRecordResponse::from)
                .toList();
        return new LoggedSessionResponse(
                s.getId(),
                s.getWorkoutId(),
                s.getWorkoutName(),
                s.getDurationSeconds(),
                s.totalVolumeKg(),
                s.getCompletedAt(),
                prs
        );
    }

    public record PersonalRecordResponse(
            String exerciseName,
            double previousOneRepMaxKg,
            double newOneRepMaxKg,
            double improvementKg,
            double weightKg,
            int repetitions
    ) {
        public static PersonalRecordResponse from(PersonalRecord pr) {
            return new PersonalRecordResponse(
                    pr.exerciseName(),
                    pr.previousOneRepMaxKg(),
                    pr.newOneRepMaxKg(),
                    pr.improvementKg(),
                    pr.weightKg(),
                    pr.repetitions()
            );
        }
    }
}
