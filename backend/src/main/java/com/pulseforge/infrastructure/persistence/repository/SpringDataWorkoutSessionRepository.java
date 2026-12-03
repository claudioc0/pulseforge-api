package com.pulseforge.infrastructure.persistence.repository;

import com.pulseforge.infrastructure.persistence.entity.WorkoutSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SpringDataWorkoutSessionRepository extends JpaRepository<WorkoutSessionEntity, UUID> {
    List<WorkoutSessionEntity> findAllByOrderByCompletedAtDesc();

    List<WorkoutSessionEntity> findByCompletedAtGreaterThanEqualOrderByCompletedAtDesc(Instant since);
}
