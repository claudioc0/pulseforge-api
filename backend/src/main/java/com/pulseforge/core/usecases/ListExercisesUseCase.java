package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.Exercise;
import com.pulseforge.core.domain.MuscleGroup;
import com.pulseforge.core.usecases.ports.ExerciseRepository;
import com.pulseforge.core.usecases.ports.ListExercisesInputPort;

import java.util.List;
import java.util.Objects;

public final class ListExercisesUseCase implements ListExercisesInputPort {

    private final ExerciseRepository exerciseRepository;

    public ListExercisesUseCase(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = Objects.requireNonNull(exerciseRepository, "exerciseRepository must not be null");
    }

    @Override
    public List<Exercise> execute(MuscleGroup muscleGroupFilter) {
        if (muscleGroupFilter == null) {
            return exerciseRepository.findAll();
        }
        return exerciseRepository.findByMuscleGroup(muscleGroupFilter);
    }
}
