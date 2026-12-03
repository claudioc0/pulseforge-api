package com.pulseforge.infrastructure.persistence.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "workout_sessions")
public class WorkoutSessionEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "workout_id")
    private UUID workoutId;

    @Column(name = "workout_name", nullable = false, length = 100)
    private String workoutName;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("setOrder ASC")
    @BatchSize(size = 25)
    private List<WorkoutSessionSetEntity> sets = new ArrayList<>();

    public WorkoutSessionEntity() {}

    public WorkoutSessionEntity(
            UUID id,
            UUID userId,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            Instant completedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.workoutId = workoutId;
        this.workoutName = workoutName;
        this.durationSeconds = durationSeconds;
        this.completedAt = completedAt;
    }

    public void addSet(WorkoutSessionSetEntity setEntity) {
        sets.add(setEntity);
        setEntity.setSession(this);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public UUID getWorkoutId() { return workoutId; }
    public void setWorkoutId(UUID workoutId) { this.workoutId = workoutId; }
    public String getWorkoutName() { return workoutName; }
    public void setWorkoutName(String workoutName) { this.workoutName = workoutName; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public List<WorkoutSessionSetEntity> getSets() { return sets; }
    public void setSets(List<WorkoutSessionSetEntity> sets) { this.sets = sets; }
}
