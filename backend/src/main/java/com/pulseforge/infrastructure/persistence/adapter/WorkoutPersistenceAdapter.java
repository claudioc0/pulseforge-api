package com.pulseforge.infrastructure.persistence.adapter;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.usecases.ports.WorkoutRepository;
import com.pulseforge.infrastructure.persistence.entity.ExerciseSetEntity;
import com.pulseforge.infrastructure.persistence.entity.WorkoutEntity;
import com.pulseforge.infrastructure.persistence.repository.SpringDataWorkoutRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class WorkoutPersistenceAdapter implements WorkoutRepository {

    private final SpringDataWorkoutRepository springDataWorkoutRepository;

    public WorkoutPersistenceAdapter(SpringDataWorkoutRepository springDataWorkoutRepository) {
        this.springDataWorkoutRepository = springDataWorkoutRepository;
    }

    @Override
    @Transactional
    public Workout save(Workout workout) {
        WorkoutEntity entity = springDataWorkoutRepository.findById(workout.getId())
                .map(existing -> {
                    existing.setName(workout.getName());
                    existing.setDescription(workout.getDescription());
                    existing.setUpdatedAt(workout.getUpdatedAt());
                    existing.replaceSets(toSetEntities(workout.getSets()));
                    return existing;
                })
                .orElseGet(() -> toNewEntity(workout));

        WorkoutEntity saved = springDataWorkoutRepository.saveAndFlush(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Workout> findByIdAndUserId(UUID id, UUID userId) {
        return springDataWorkoutRepository.findByIdAndUserId(id, userId)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Workout> findAllByUserId(UUID userId, PageQuery pageQuery) {
        PageRequest pageable = PageRequest.of(
                pageQuery.page(),
                pageQuery.size(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<WorkoutEntity> page = springDataWorkoutRepository.findAllByUserId(userId, pageable);
        List<Workout> items = page.getContent().stream()
                .map(this::toDomain)
                .toList();

        return new PageResult<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdAndUserId(UUID id, UUID userId) {
        return springDataWorkoutRepository.existsByIdAndUserId(id, userId);
    }

    @Override
    @Transactional
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        springDataWorkoutRepository.deleteByIdAndUserId(id, userId);
    }

    private WorkoutEntity toNewEntity(Workout workout) {
        WorkoutEntity entity = new WorkoutEntity(
                workout.getId(),
                workout.getUserId(),
                workout.getName(),
                workout.getDescription(),
                workout.getCreatedAt(),
                workout.getUpdatedAt()
        );
        toSetEntities(workout.getSets()).forEach(entity::addSet);
        return entity;
    }

    private List<ExerciseSetEntity> toSetEntities(List<ExerciseSet> sets) {
        List<ExerciseSetEntity> entities = new ArrayList<>(sets.size());
        for (int i = 0; i < sets.size(); i++) {
            ExerciseSet set = sets.get(i);
            entities.add(new ExerciseSetEntity(
                    i,
                    set.exerciseName(),
                    set.repetitions(),
                    set.weightKg(),
                    set.restSeconds()
            ));
        }
        return entities;
    }

    private Workout toDomain(WorkoutEntity entity) {
        var sets = entity.getSets().stream()
                .map(s -> new ExerciseSet(
                        s.getExerciseName(),
                        s.getRepetitions(),
                        s.getWeightKg(),
                        s.getRestSeconds()
                ))
                .toList();
        return Workout.reconstitute(
                entity.getId(),
                entity.getUserId(),
                entity.getName(),
                entity.getDescription(),
                sets,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
