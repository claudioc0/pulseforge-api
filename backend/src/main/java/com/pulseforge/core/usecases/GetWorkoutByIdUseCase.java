package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.domain.WorkoutNotFoundException;
import com.pulseforge.core.usecases.ports.GetWorkoutByIdInputPort;
import com.pulseforge.core.usecases.ports.WorkoutRepository;

import java.util.Objects;
import java.util.UUID;

public final class GetWorkoutByIdUseCase implements GetWorkoutByIdInputPort {

    private final WorkoutRepository workoutRepository;

    public GetWorkoutByIdUseCase(WorkoutRepository workoutRepository) {
        this.workoutRepository = Objects.requireNonNull(workoutRepository, "workoutRepository must not be null");
    }

    @Override
    public Workout execute(UUID id) {
        Objects.requireNonNull(id, "id must not be null");
        return workoutRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException(id));
    }
}
