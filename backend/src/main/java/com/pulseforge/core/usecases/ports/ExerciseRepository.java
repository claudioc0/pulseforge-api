package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.Exercise;
import com.pulseforge.core.domain.MuscleGroup;

import java.util.List;

public interface ExerciseRepository {
    List<Exercise> findAll();

    List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup);
}
