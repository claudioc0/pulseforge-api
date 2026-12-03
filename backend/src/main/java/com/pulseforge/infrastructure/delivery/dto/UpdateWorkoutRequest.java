package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.infrastructure.delivery.dto.CreateWorkoutRequest.ExerciseSetRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(description = "Payload para atualização completa de um treino existente")
public record UpdateWorkoutRequest(
        @Schema(description = "Nome do treino", example = "Push A — Força Superior (Semana 2)")
        @NotBlank(message = "Workout name is required")
        @Size(max = 100, message = "Workout name must not exceed 100 characters")
        String name,

        @Schema(description = "Descrição opcional do treino", example = "Aumento de 2.5kg nos compostos")
        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,

        @Schema(description = "Lista ordenada atualizada de séries do treino")
        @NotEmpty(message = "Workout must contain at least one exercise set")
        @Valid
        List<@NotNull(message = "Exercise set item must not be null") ExerciseSetRequest> sets
) {}
