package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.PersonalRecord;
import com.pulseforge.core.domain.ProgressCalculator;
import com.pulseforge.core.domain.WorkoutSession;
import com.pulseforge.core.domain.WorkoutValidationException;
import com.pulseforge.core.usecases.ports.LogWorkoutSessionInputPort;
import com.pulseforge.core.usecases.ports.WorkoutSessionRepository;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class LogWorkoutSessionUseCase implements LogWorkoutSessionInputPort {

    private final WorkoutSessionRepository sessionRepository;

    public LogWorkoutSessionUseCase(WorkoutSessionRepository sessionRepository) {
        this.sessionRepository = Objects.requireNonNull(sessionRepository, "sessionRepository must not be null");
    }

    @Override
    public LoggedSessionResult execute(LogSessionCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Objects.requireNonNull(command.userId(), "command.userId must not be null");
        if (command.sets() == null || command.sets().isEmpty()) {
            throw new WorkoutValidationException("Completed session must contain at least one exercise set");
        }

        List<ExerciseSet> completedSets = command.sets().stream()
                .map(s -> {
                    if (s == null) {
                        throw new WorkoutValidationException("Completed set item must not be null");
                    }
                    return new ExerciseSet(s.exerciseName(), s.repetitions(), s.weightKg(), s.restSeconds());
                })
                .toList();

        List<WorkoutSession> previousSessions = sessionRepository.findAllByUserIdOrderByCompletedAtDesc(command.userId());

        WorkoutSession newSession = WorkoutSession.log(
                command.userId(),
                command.workoutId(),
                command.workoutName(),
                command.durationSeconds(),
                completedSets,
                Instant.now()
        );

        List<PersonalRecord> prs = ProgressCalculator.detectPersonalRecords(newSession, previousSessions);
        WorkoutSession saved = sessionRepository.save(newSession);

        return new LoggedSessionResult(saved, prs);
    }
}
