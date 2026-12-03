package com.pulseforge.infrastructure.configuration;

import com.pulseforge.core.usecases.*;
import com.pulseforge.core.usecases.ports.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkoutConfiguration {

    @Bean
    public RegisterUserInputPort registerUserInputPort(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider
    ) {
        return new RegisterUserUseCase(userRepository, passwordHasher, tokenProvider);
    }

    @Bean
    public AuthenticateUserInputPort authenticateUserInputPort(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider
    ) {
        return new AuthenticateUserUseCase(userRepository, passwordHasher, tokenProvider);
    }

    @Bean
    public CreateWorkoutInputPort createWorkoutInputPort(WorkoutRepository workoutRepository) {
        return new CreateWorkoutUseCase(workoutRepository);
    }

    @Bean
    public GetWorkoutByIdInputPort getWorkoutByIdInputPort(WorkoutRepository workoutRepository) {
        return new GetWorkoutByIdUseCase(workoutRepository);
    }

    @Bean
    public ListWorkoutsInputPort listWorkoutsInputPort(WorkoutRepository workoutRepository) {
        return new ListWorkoutsUseCase(workoutRepository);
    }

    @Bean
    public UpdateWorkoutInputPort updateWorkoutInputPort(WorkoutRepository workoutRepository) {
        return new UpdateWorkoutUseCase(workoutRepository);
    }

    @Bean
    public DeleteWorkoutInputPort deleteWorkoutInputPort(WorkoutRepository workoutRepository) {
        return new DeleteWorkoutUseCase(workoutRepository);
    }

    @Bean
    public ListExercisesInputPort listExercisesInputPort(ExerciseRepository exerciseRepository) {
        return new ListExercisesUseCase(exerciseRepository);
    }

    @Bean
    public LogWorkoutSessionInputPort logWorkoutSessionInputPort(WorkoutSessionRepository sessionRepository) {
        return new LogWorkoutSessionUseCase(sessionRepository);
    }

    @Bean
    public GetProgressSummaryInputPort getProgressSummaryInputPort(WorkoutSessionRepository sessionRepository) {
        return new GetProgressSummaryUseCase(sessionRepository);
    }
}
