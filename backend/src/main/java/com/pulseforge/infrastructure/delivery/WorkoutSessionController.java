package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.usecases.ports.LogWorkoutSessionInputPort;
import com.pulseforge.core.usecases.ports.LogWorkoutSessionInputPort.LogSessionCommand;
import com.pulseforge.core.usecases.ports.LogWorkoutSessionInputPort.LoggedSessionResult;
import com.pulseforge.infrastructure.delivery.dto.LogWorkoutSessionRequest;
import com.pulseforge.infrastructure.delivery.dto.LoggedSessionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@Tag(name = "Workout Sessions", description = "Registro de treinos executados e detecção automática de Recordes Pessoais (PRs)")
public class WorkoutSessionController {

    private final LogWorkoutSessionInputPort logWorkoutSessionInputPort;

    public WorkoutSessionController(LogWorkoutSessionInputPort logWorkoutSessionInputPort) {
        this.logWorkoutSessionInputPort = logWorkoutSessionInputPort;
    }

    @PostMapping
    @Operation(summary = "Registra uma sessão de treino concluída para o atleta autenticado e retorna PRs batidos")
    public ResponseEntity<LoggedSessionResponse> logSession(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid LogWorkoutSessionRequest request
    ) {
        UUID userId = UUID.fromString(jwt.getSubject());
        List<LogSessionCommand.CompletedSetCommand> sets = request.sets().stream()
                .map(s -> new LogSessionCommand.CompletedSetCommand(
                        s.exerciseName(),
                        s.repetitions(),
                        s.weightKg(),
                        s.restSeconds()
                ))
                .toList();

        LogSessionCommand command = new LogSessionCommand(
                userId,
                request.workoutId(),
                request.workoutName(),
                request.durationSeconds(),
                sets
        );

        LoggedSessionResult result = logWorkoutSessionInputPort.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(LoggedSessionResponse.from(result));
    }
}
