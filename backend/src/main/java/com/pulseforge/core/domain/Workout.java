package com.pulseforge.core.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root representing a workout routine owned by an athlete (userId).
 * Zero dependencies on any framework or external library.
 */
public final class Workout {

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final UUID id;
    private final UUID userId;
    private final String name;
    private final String description;
    private final List<ExerciseSet> sets;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Workout(
            UUID id,
            UUID userId,
            String name,
            String description,
            List<ExerciseSet> sets,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.name = name.trim();
        this.description = description != null ? description.trim() : null;
        this.sets = List.copyOf(sets);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Workout create(UUID userId, String name, String description, List<ExerciseSet> sets) {
        Objects.requireNonNull(userId, "userId must not be null");
        validateName(name);
        validateDescription(description);
        validateSets(sets);
        Instant now = Instant.now();
        return new Workout(UUID.randomUUID(), userId, name, description, sets, now, now);
    }

    public static Workout reconstitute(
            UUID id,
            UUID userId,
            String name,
            String description,
            List<ExerciseSet> sets,
            Instant createdAt,
            Instant updatedAt
    ) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(userId, "userId must not be null");
        validateName(name);
        validateDescription(description);
        validateSets(sets);
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        Instant resolvedUpdatedAt = updatedAt != null ? updatedAt : createdAt;
        return new Workout(id, userId, name, description, sets, createdAt, resolvedUpdatedAt);
    }

    public Workout update(String name, String description, List<ExerciseSet> sets) {
        validateName(name);
        validateDescription(description);
        validateSets(sets);
        return new Workout(this.id, this.userId, name, description, sets, this.createdAt, Instant.now());
    }

    public double totalVolumeKg() {
        double sum = sets.stream().mapToDouble(ExerciseSet::volumeKg).sum();
        return Math.round(sum * 100.0) / 100.0;
    }

    public int totalRestSeconds() {
        return sets.stream().mapToInt(ExerciseSet::restSeconds).sum();
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new WorkoutValidationException("Workout name must not be blank");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new WorkoutValidationException("Workout name must not exceed 100 characters");
        }
    }

    private static void validateDescription(String description) {
        if (description != null && description.trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new WorkoutValidationException("Workout description must not exceed 500 characters");
        }
    }

    private static void validateSets(List<ExerciseSet> sets) {
        if (sets == null || sets.isEmpty()) {
            throw new WorkoutValidationException("A workout must contain at least one exercise set");
        }
        if (sets.stream().anyMatch(Objects::isNull)) {
            throw new WorkoutValidationException("Exercise sets must not contain null elements");
        }
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<ExerciseSet> getSets() { return sets; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Workout other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Workout{id=" + id + ", userId=" + userId + ", name='" + name + "', sets=" + sets.size() + "}";
    }
}
