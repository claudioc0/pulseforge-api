package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.domain.WorkoutValidationException;
import com.pulseforge.core.usecases.ports.CreateWorkoutInputPort;
import com.pulseforge.core.usecases.ports.WorkoutRepository;

import java.util.List;
import java.util.Objects;

public final class CreateWorkoutUseCase implements CreateWorkoutInputPort {

    private final WorkoutRepository workoutRepository;

    public CreateWorkoutUseCase(WorkoutRepository workoutRepository) {
        this.workoutRepository = Objects.requireNonNull(workoutRepository, "workoutRepository must not be null");
    }

    @Override
    public Workout execute(CreateWorkoutCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        Objects.requireNonNull(command.userId(), "command.userId must not be null");

        List<ExerciseSet> sets = mapToExerciseSets(command.sets());
        Workout workout = Workout.create(command.userId(), command.name(), command.description(), sets);

        return workoutRepository.save(workout);
    }

    private List<ExerciseSet> mapToExerciseSets(List<CreateWorkoutCommand.ExerciseSetCommand> setCommands) {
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
