package com.pulseforge.infrastructure.persistence.repository;

import com.pulseforge.core.domain.MuscleGroup;
import com.pulseforge.infrastructure.persistence.entity.ExerciseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataExerciseRepository extends JpaRepository<ExerciseEntity, UUID> {
    List<ExerciseEntity> findAllByOrderByNameAsc();

    List<ExerciseEntity> findByMuscleGroupOrderByNameAsc(MuscleGroup muscleGroup);
}
