package com.pulseforge.infrastructure.persistence.repository;

import com.pulseforge.infrastructure.persistence.entity.WorkoutEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataWorkoutRepository extends JpaRepository<WorkoutEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "sets")
    Optional<WorkoutEntity> findById(UUID id);

    @EntityGraph(attributePaths = "sets")
    Optional<WorkoutEntity> findByIdAndUserId(UUID id, UUID userId);

    Page<WorkoutEntity> findAllByUserId(UUID userId, Pageable pageable);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
