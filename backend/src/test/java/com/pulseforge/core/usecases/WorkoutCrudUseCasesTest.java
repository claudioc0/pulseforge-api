package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.*;
import com.pulseforge.core.usecases.ports.UpdateWorkoutInputPort.UpdateWorkoutCommand;
import com.pulseforge.core.usecases.ports.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Workout Read, Update & Delete Use Cases")
class WorkoutCrudUseCasesTest {

    private WorkoutRepository workoutRepository;
    private GetWorkoutByIdUseCase getWorkoutByIdUseCase;
    private ListWorkoutsUseCase listWorkoutsUseCase;
    private UpdateWorkoutUseCase updateWorkoutUseCase;
    private DeleteWorkoutUseCase deleteWorkoutUseCase;

    @BeforeEach
    void setUp() {
        workoutRepository = mock(WorkoutRepository.class);
        getWorkoutByIdUseCase = new GetWorkoutByIdUseCase(workoutRepository);
        listWorkoutsUseCase = new ListWorkoutsUseCase(workoutRepository);
        updateWorkoutUseCase = new UpdateWorkoutUseCase(workoutRepository);
        deleteWorkoutUseCase = new DeleteWorkoutUseCase(workoutRepository);
    }

    @Test
    @DisplayName("GetWorkoutByIdUseCase should throw WorkoutNotFoundException when absent")
    void shouldThrowWhenWorkoutNotFoundById() {
        UUID id = UUID.randomUUID();
        when(workoutRepository.findById(id)).thenReturn(Optional.empty());

        assertThatExceptionOfType(WorkoutNotFoundException.class)
                .isThrownBy(() -> getWorkoutByIdUseCase.execute(id))
                .withMessageContaining(id.toString());
    }

    @Test
    @DisplayName("ListWorkoutsUseCase should return paginated workouts")
    void shouldReturnPaginatedWorkouts() {
        Workout sample = Workout.create("Leg Day", null, List.of(new ExerciseSet("Squat", 5, 100.0, 120)));
        PageQuery query = new PageQuery(0, 10);
        when(workoutRepository.findAll(query)).thenReturn(new PageResult<>(List.of(sample), 0, 10, 1, 1));

        PageResult<Workout> result = listWorkoutsUseCase.execute(query);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("UpdateWorkoutUseCase should update existing workout and preserve ID")
    void shouldUpdateExistingWorkout() {
        Workout existing = Workout.create("Push V1", "Initial", List.of(new ExerciseSet("Bench", 8, 70.0, 90)));
        when(workoutRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(workoutRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new UpdateWorkoutCommand(
                existing.getId(),
                "Push V2",
                "Progressed",
                List.of(new UpdateWorkoutCommand.ExerciseSetCommand("Bench", 8, 75.0, 90))
        );

        Workout updated = updateWorkoutUseCase.execute(cmd);

        assertThat(updated.getId()).isEqualTo(existing.getId());
        assertThat(updated.getName()).isEqualTo("Push V2");
        assertThat(updated.totalVolumeKg()).isEqualTo(600.0);
        verify(workoutRepository).save(any(Workout.class));
    }

    @Test
    @DisplayName("DeleteWorkoutUseCase should throw when workout does not exist")
    void shouldThrowOnDeleteWhenMissing() {
        UUID id = UUID.randomUUID();
        when(workoutRepository.existsById(id)).thenReturn(false);

        assertThatExceptionOfType(WorkoutNotFoundException.class)
                .isThrownBy(() -> deleteWorkoutUseCase.execute(id));

        verify(workoutRepository, never()).deleteById(any());
    }
}
