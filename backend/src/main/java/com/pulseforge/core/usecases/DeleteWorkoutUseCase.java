package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.WorkoutNotFoundException;
import com.pulseforge.core.usecases.ports.DeleteWorkoutInputPort;
import com.pulseforge.core.usecases.ports.WorkoutRepository;

import java.util.Objects;
import java.util.UUID;

public final class DeleteWorkoutUseCase implements DeleteWorkoutInputPort {

    private final WorkoutRepository workoutRepository;

    public DeleteWorkoutUseCase(WorkoutRepository workoutRepository) {
        this.workoutRepository = Objects.requireNonNull(workoutRepository, "workoutRepository must not be null");
    }

    @Override
    public void execute(UUID id) {
        Objects.requireNonNull(id, "id must not be null");
        if (!workoutRepository.existsById(id)) {
            throw new WorkoutNotFoundException(id);
        }
        workoutRepository.deleteById(id);
    }
}
