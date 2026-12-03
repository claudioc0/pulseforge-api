package com.pulseforge.infrastructure.delivery.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(description = "Payload para criação de uma ficha/sessão de treino")
public record CreateWorkoutRequest(
        @Schema(description = "Nome do treino", example = "Push A — Força Superior")
        @NotBlank(message = "Workout name is required")
        @Size(max = 100, message = "Workout name must not exceed 100 characters")
        String name,

        @Schema(description = "Descrição opcional do treino", example = "Foco em progressão de carga no supino e desenvolvimento")
        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,

        @Schema(description = "Lista ordenada de séries do treino")
        @NotEmpty(message = "Workout must contain at least one exercise set")
        @Valid
        List<@NotNull(message = "Exercise set item must not be null") ExerciseSetRequest> sets
) {
    public record ExerciseSetRequest(
            @Schema(description = "Nome do exercício", example = "Supino Reto com Barra")
            @NotBlank(message = "Exercise name is required")
            @Size(max = 100, message = "Exercise name must not exceed 100 characters")
            String exerciseName,

            @Schema(description = "Número de repetições", example = "8")
            @Positive(message = "Repetitions must be greater than zero")
            int repetitions,

            @Schema(description = "Carga em quilogramas (0 para peso corporal)", example = "80.0")
            @PositiveOrZero(message = "Weight cannot be negative")
            double weightKg,

            @Schema(description = "Tempo de descanso em segundos", example = "120")
            @PositiveOrZero(message = "Rest time cannot be negative")
            int restSeconds
    ) {}
}
