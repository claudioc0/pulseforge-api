package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.domain.MuscleGroup;
import com.pulseforge.core.usecases.ports.ListExercisesInputPort;
import com.pulseforge.infrastructure.delivery.dto.ExerciseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exercises")
@Tag(name = "Exercises Catalog", description = "Catálogo padronizado de exercícios por grupo muscular e equipamento")
public class ExerciseController {

    private final ListExercisesInputPort listExercisesInputPort;

    public ExerciseController(ListExercisesInputPort listExercisesInputPort) {
        this.listExercisesInputPort = listExercisesInputPort;
    }

    @GetMapping
    @Operation(summary = "Lista exercícios do catálogo, opcionalmente filtrados por grupo muscular")
    public ResponseEntity<List<ExerciseResponse>> listExercises(
            @RequestParam(required = false) MuscleGroup muscleGroup
    ) {
        List<ExerciseResponse> response = listExercisesInputPort.execute(muscleGroup).stream()
                .map(ExerciseResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }
}
