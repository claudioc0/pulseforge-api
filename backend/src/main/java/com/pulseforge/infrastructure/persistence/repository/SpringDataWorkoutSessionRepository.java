package com.pulseforge.infrastructure.persistence.repository;

import com.pulseforge.infrastructure.persistence.entity.WorkoutSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataWorkoutSessionRepository extends JpaRepository<WorkoutSessionEntity, UUID> {
    List<WorkoutSessionEntity> findAllByUserIdOrderByCompletedAtDesc(UUID userId);
}
