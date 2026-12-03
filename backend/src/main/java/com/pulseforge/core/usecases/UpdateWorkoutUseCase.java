package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.domain.WorkoutNotFoundException;
import com.pulseforge.core.domain.WorkoutValidationException;
import com.pulseforge.core.usecases.ports.UpdateWorkoutInputPort;
import com.pulseforge.core.usecases.ports.WorkoutRepository;

import java.util.List;
import java.util.Objects;

public final class UpdateWorkoutUseCase implements UpdateWorkoutInputPort {

    private final WorkoutRepository workoutRepository;

    public UpdateWorkoutUseCase(WorkoutRepository workoutRepository) {
        this.workoutRepository = Objects.requireNonNull(workoutRepository, "workoutRepository must not be null");
    }

    @Override
    public Workout execute(UpdateWorkoutCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Objects.requireNonNull(command.userId(), "command.userId must not be null");
        Objects.requireNonNull(command.id(), "command.id must not be null");

        Workout existing = workoutRepository.findByIdAndUserId(command.id(), command.userId())
                .orElseThrow(() -> new WorkoutNotFoundException(command.id()));

        List<ExerciseSet> updatedSets = mapToExerciseSets(command.sets());
        Workout updated = existing.update(command.name(), command.description(), updatedSets);

        return workoutRepository.save(updated);
    }

    private List<ExerciseSet> mapToExerciseSets(List<UpdateWorkoutCommand.ExerciseSetCommand> setCommands) {
        if (setCommands == null || setCommands.isEmpty()) {
            throw new WorkoutValidationException("A workout must contain at least one exercise set");
        }
        return setCommands.stream()
                .map(cmd -> {
                    if (cmd == null) {
                        throw new WorkoutValidationException("Exercise set item must not be null");
                    }
                    return new ExerciseSet(
                            cmd.exerciseName(),
                            cmd.repetitions(),
                            cmd.weightKg(),
                            cmd.restSeconds()
                    );
                })
                .toList();
    }
}
