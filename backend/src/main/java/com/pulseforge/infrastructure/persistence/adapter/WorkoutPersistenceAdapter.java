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

/**
 * Persistence Adapter: implements the core {@link WorkoutRepository} output port
 * using Spring Data JPA. Responsible for mapping between domain objects and JPA entities.
 */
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
    public Optional<Workout> findById(UUID id) {
        return springDataWorkoutRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Workout> findAll(PageQuery pageQuery) {
        PageRequest pageable = PageRequest.of(
                pageQuery.page(),
                pageQuery.size(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<WorkoutEntity> page = springDataWorkoutRepository.findAll(pageable);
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
    public boolean existsById(UUID id) {
        return springDataWorkoutRepository.existsById(id);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        springDataWorkoutRepository.deleteById(id);
    }

    private WorkoutEntity toNewEntity(Workout workout) {
        WorkoutEntity entity = new WorkoutEntity(
                workout.getId(),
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
                entity.getName(),
                entity.getDescription(),
                sets,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
