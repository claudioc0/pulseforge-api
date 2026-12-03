package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.usecases.ports.ListWorkoutsInputPort;
import com.pulseforge.core.usecases.ports.WorkoutRepository;

import java.util.Objects;
import java.util.UUID;

public final class ListWorkoutsUseCase implements ListWorkoutsInputPort {

    private final WorkoutRepository workoutRepository;

    public ListWorkoutsUseCase(WorkoutRepository workoutRepository) {
        this.workoutRepository = Objects.requireNonNull(workoutRepository, "workoutRepository must not be null");
    }

    @Override
    public PageResult<Workout> execute(UUID userId, PageQuery pageQuery) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(pageQuery, "pageQuery must not be null");
        return workoutRepository.findAllByUserId(userId, pageQuery);
    }
}
