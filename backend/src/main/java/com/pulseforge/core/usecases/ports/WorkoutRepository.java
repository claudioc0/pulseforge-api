package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository {
    Workout save(Workout workout);

    Optional<Workout> findByIdAndUserId(UUID id, UUID userId);

    PageResult<Workout> findAllByUserId(UUID userId, PageQuery pageQuery);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
