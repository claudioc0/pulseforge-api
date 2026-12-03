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

    private static final UUID USER_ID = User.DEMO_USER_ID;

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
    @DisplayName("GetWorkoutByIdUseCase should throw WorkoutNotFoundException when absent for user")
    void shouldThrowWhenWorkoutNotFoundById() {
        UUID id = UUID.randomUUID();
        when(workoutRepository.findByIdAndUserId(id, USER_ID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(WorkoutNotFoundException.class)
                .isThrownBy(() -> getWorkoutByIdUseCase.execute(USER_ID, id))
                .withMessageContaining(id.toString());
    }

    @Test
    @DisplayName("ListWorkoutsUseCase should return paginated workouts for user")
    void shouldReturnPaginatedWorkouts() {
        Workout sample = Workout.create(USER_ID, "Leg Day", null, List.of(new ExerciseSet("Squat", 5, 100.0, 120)));
        PageQuery query = new PageQuery(0, 10);
        when(workoutRepository.findAllByUserId(USER_ID, query)).thenReturn(new PageResult<>(List.of(sample), 0, 10, 1, 1));

        PageResult<Workout> result = listWorkoutsUseCase.execute(USER_ID, query);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("UpdateWorkoutUseCase should update existing workout and preserve ID and userId")
    void shouldUpdateExistingWorkout() {
        Workout existing = Workout.create(USER_ID, "Push V1", "Initial", List.of(new ExerciseSet("Bench", 8, 70.0, 90)));
        when(workoutRepository.findByIdAndUserId(existing.getId(), USER_ID)).thenReturn(Optional.of(existing));
        when(workoutRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new UpdateWorkoutCommand(
                USER_ID,
                existing.getId(),
                "Push V2",
                "Progressed",
                List.of(new UpdateWorkoutCommand.ExerciseSetCommand("Bench", 8, 75.0, 90))
        );

        Workout updated = updateWorkoutUseCase.execute(cmd);

        assertThat(updated.getId()).isEqualTo(existing.getId());
        assertThat(updated.getUserId()).isEqualTo(USER_ID);
        assertThat(updated.getName()).isEqualTo("Push V2");
        assertThat(updated.totalVolumeKg()).isEqualTo(600.0);
        verify(workoutRepository).save(any(Workout.class));
    }

    @Test
    @DisplayName("DeleteWorkoutUseCase should throw when workout does not belong to user")
    void shouldThrowOnDeleteWhenMissing() {
        UUID id = UUID.randomUUID();
        when(workoutRepository.existsByIdAndUserId(id, USER_ID)).thenReturn(false);

        assertThatExceptionOfType(WorkoutNotFoundException.class)
                .isThrownBy(() -> deleteWorkoutUseCase.execute(USER_ID, id));

        verify(workoutRepository, never()).deleteByIdAndUserId(any(), any());
    }
}
