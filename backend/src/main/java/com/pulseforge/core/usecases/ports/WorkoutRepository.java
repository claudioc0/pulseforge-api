package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;

import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository {
    Workout save(Workout workout);

    Optional<Workout> findById(UUID id);

    PageResult<Workout> findAll(PageQuery pageQuery);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
