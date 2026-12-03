package com.pulseforge.infrastructure.persistence.adapter;

import com.pulseforge.core.domain.Exercise;
import com.pulseforge.core.domain.MuscleGroup;
import com.pulseforge.core.usecases.ports.ExerciseRepository;
import com.pulseforge.infrastructure.persistence.entity.ExerciseEntity;
import com.pulseforge.infrastructure.persistence.repository.SpringDataExerciseRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ExercisePersistenceAdapter implements ExerciseRepository {

    private final SpringDataExerciseRepository repository;

    public ExercisePersistenceAdapter(SpringDataExerciseRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Exercise> findAll() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Exercise> findByMuscleGroup(MuscleGroup muscleGroup) {
        return repository.findByMuscleGroupOrderByNameAsc(muscleGroup).stream()
                .map(this::toDomain)
                .toList();
    }

    private Exercise toDomain(ExerciseEntity entity) {
        return new Exercise(entity.getId(), entity.getName(), entity.getMuscleGroup(), entity.getEquipment());
    }
}
