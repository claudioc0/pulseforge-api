package com.pulseforge.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root representing an actually executed workout session owned by an athlete (userId).
 */
public final class WorkoutSession {

    private final UUID id;
    private final UUID userId;
    private final UUID workoutId;
    private final String workoutName;
    private final int durationSeconds;
    private final List<ExerciseSet> completedSets;
    private final Instant completedAt;

    private WorkoutSession(
            UUID id,
            UUID userId,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            List<ExerciseSet> completedSets,
            Instant completedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.workoutId = workoutId;
        this.workoutName = workoutName.trim();
        this.durationSeconds = durationSeconds;
        this.completedSets = List.copyOf(completedSets);
        this.completedAt = completedAt;
    }

    public static WorkoutSession log(
            UUID userId,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            List<ExerciseSet> completedSets,
            Instant completedAt
    ) {
        Objects.requireNonNull(userId, "userId must not be null");
        validate(workoutName, durationSeconds, completedSets);
        Instant resolvedCompletedAt = completedAt != null ? completedAt : Instant.now();
        return new WorkoutSession(
                UUID.randomUUID(),
                userId,
                workoutId,
                workoutName,
                durationSeconds,
                completedSets,
                resolvedCompletedAt
        );
    }

    public static WorkoutSession reconstitute(
            UUID id,
            UUID userId,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            List<ExerciseSet> completedSets,
            Instant completedAt
    ) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(userId, "userId must not be null");
        validate(workoutName, durationSeconds, completedSets);
        Objects.requireNonNull(completedAt, "completedAt must not be null");
        return new WorkoutSession(id, userId, workoutId, workoutName, durationSeconds, completedSets, completedAt);
    }

    public double totalVolumeKg() {
        double sum = completedSets.stream().mapToDouble(ExerciseSet::volumeKg).sum();
        return Math.round(sum * 100.0) / 100.0;
    }

    private static void validate(String workoutName, int durationSeconds, List<ExerciseSet> completedSets) {
        if (workoutName == null || workoutName.isBlank()) {
            throw new WorkoutValidationException("Session workout name must not be blank");
        }
        if (durationSeconds <= 0) {
            throw new WorkoutValidationException("Session duration must be greater than zero");
        }
        if (completedSets == null || completedSets.isEmpty()) {
            throw new WorkoutValidationException("Completed session must contain at least one exercise set");
        }
        if (completedSets.stream().anyMatch(Objects::isNull)) {
            throw new WorkoutValidationException("Completed sets must not contain null elements");
        }
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getWorkoutId() { return workoutId; }
    public String getWorkoutName() { return workoutName; }
    public int getDurationSeconds() { return durationSeconds; }
    public List<ExerciseSet> getCompletedSets() { return completedSets; }
    public Instant getCompletedAt() { return completedAt; }
}
