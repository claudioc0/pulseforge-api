package com.pulseforge.infrastructure.persistence.adapter;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.WorkoutSession;
import com.pulseforge.core.usecases.ports.WorkoutSessionRepository;
import com.pulseforge.infrastructure.persistence.entity.WorkoutSessionEntity;
import com.pulseforge.infrastructure.persistence.entity.WorkoutSessionSetEntity;
import com.pulseforge.infrastructure.persistence.repository.SpringDataWorkoutSessionRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class WorkoutSessionPersistenceAdapter implements WorkoutSessionRepository {

    private final SpringDataWorkoutSessionRepository repository;

    public WorkoutSessionPersistenceAdapter(SpringDataWorkoutSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public WorkoutSession save(WorkoutSession session) {
        WorkoutSessionEntity entity = new WorkoutSessionEntity(
                session.getId(),
                session.getWorkoutId(),
                session.getWorkoutName(),
                session.getDurationSeconds(),
                session.getCompletedAt()
        );
        List<ExerciseSet> sets = session.getCompletedSets();
        for (int i = 0; i < sets.size(); i++) {
            ExerciseSet s = sets.get(i);
            entity.addSet(new WorkoutSessionSetEntity(
                    i,
                    s.exerciseName(),
                    s.repetitions(),
                    s.weightKg(),
                    s.restSeconds()
            ));
        }

        WorkoutSessionEntity saved = repository.saveAndFlush(entity);
        return toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutSession> findAllOrderByCompletedAtDesc() {
        return repository.findAllByOrderByCompletedAtDesc().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutSession> findSince(Instant since) {
        return repository.findByCompletedAtGreaterThanEqualOrderByCompletedAtDesc(since).stream()
                .map(this::toDomain)
                .toList();
    }

    private WorkoutSession toDomain(WorkoutSessionEntity entity) {
        List<ExerciseSet> sets = entity.getSets().stream()
                .map(s -> new ExerciseSet(
                        s.getExerciseName(),
                        s.getRepetitions(),
                        s.getWeightKg(),
                        s.getRestSeconds()
                ))
                .toList();
        return WorkoutSession.reconstitute(
                entity.getId(),
                entity.getWorkoutId(),
                entity.getWorkoutName(),
                entity.getDurationSeconds(),
                sets,
                entity.getCompletedAt()
        );
    }
}
