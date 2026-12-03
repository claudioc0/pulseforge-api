package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;
import com.pulseforge.core.usecases.ports.*;
import com.pulseforge.core.usecases.ports.CreateWorkoutInputPort.CreateWorkoutCommand;
import com.pulseforge.core.usecases.ports.UpdateWorkoutInputPort.UpdateWorkoutCommand;
import com.pulseforge.infrastructure.delivery.dto.CreateWorkoutRequest;
import com.pulseforge.infrastructure.delivery.dto.PageResponse;
import com.pulseforge.infrastructure.delivery.dto.UpdateWorkoutRequest;
import com.pulseforge.infrastructure.delivery.dto.WorkoutResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workouts")
@Tag(name = "Workouts", description = "Gestão isolada por atleta de fichas de treino e métricas de sobrecarga")
public class WorkoutController {

    private final CreateWorkoutInputPort createWorkoutInputPort;
    private final GetWorkoutByIdInputPort getWorkoutByIdInputPort;
    private final ListWorkoutsInputPort listWorkoutsInputPort;
    private final UpdateWorkoutInputPort updateWorkoutInputPort;
    private final DeleteWorkoutInputPort deleteWorkoutInputPort;

    public WorkoutController(
            CreateWorkoutInputPort createWorkoutInputPort,
            GetWorkoutByIdInputPort getWorkoutByIdInputPort,
            ListWorkoutsInputPort listWorkoutsInputPort,
            UpdateWorkoutInputPort updateWorkoutInputPort,
            DeleteWorkoutInputPort deleteWorkoutInputPort
    ) {
        this.createWorkoutInputPort = createWorkoutInputPort;
        this.getWorkoutByIdInputPort = getWorkoutByIdInputPort;
        this.listWorkoutsInputPort = listWorkoutsInputPort;
        this.updateWorkoutInputPort = updateWorkoutInputPort;
        this.deleteWorkoutInputPort = deleteWorkoutInputPort;
    }

    @PostMapping
    @Operation(summary = "Cria um novo treino para o atleta autenticado", responses = {
            @ApiResponse(responseCode = "201", description = "Treino criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos (ProblemDetail)")
    })
    public ResponseEntity<WorkoutResponse> createWorkout(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid CreateWorkoutRequest request
    ) {
        UUID userId = extractUserId(jwt);
        CreateWorkoutCommand command = toCreateCommand(userId, request);
        Workout created = createWorkoutInputPort.execute(command);
        WorkoutResponse response = WorkoutResponse.from(created);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lista treinos do atleta autenticado de forma paginada")
    public ResponseEntity<PageResponse<WorkoutResponse>> listWorkouts(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UUID userId = extractUserId(jwt);
        PageResult<Workout> result = listWorkoutsInputPort.execute(userId, new PageQuery(page, size));
        return ResponseEntity.ok(PageResponse.from(result, WorkoutResponse::from));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um treino do atleta autenticado pelo UUID")
    public ResponseEntity<WorkoutResponse> getWorkoutById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        Workout workout = getWorkoutByIdInputPort.execute(extractUserId(jwt), id);
        return ResponseEntity.ok(WorkoutResponse.from(workout));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza completamente um treino do atleta autenticado")
    public ResponseEntity<WorkoutResponse> updateWorkout(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody @Valid UpdateWorkoutRequest request
    ) {
        UpdateWorkoutCommand command = toUpdateCommand(extractUserId(jwt), id, request);
        Workout updated = updateWorkoutInputPort.execute(command);
        return ResponseEntity.ok(WorkoutResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um treino do atleta autenticado")
    public ResponseEntity<Void> deleteWorkout(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        deleteWorkoutInputPort.execute(extractUserId(jwt), id);
        return ResponseEntity.noContent().build();
    }

    private UUID extractUserId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private CreateWorkoutCommand toCreateCommand(UUID userId, CreateWorkoutRequest request) {
        List<CreateWorkoutCommand.ExerciseSetCommand> setCommands = request.sets().stream()
                .map(s -> new CreateWorkoutCommand.ExerciseSetCommand(
                        s.exerciseName(),
                        s.repetitions(),
                        s.weightKg(),
                        s.restSeconds()
                ))
                .toList();
        return new CreateWorkoutCommand(userId, request.name(), request.description(), setCommands);
    }

    private UpdateWorkoutCommand toUpdateCommand(UUID userId, UUID id, UpdateWorkoutRequest request) {
        List<UpdateWorkoutCommand.ExerciseSetCommand> setCommands = request.sets().stream()
                .map(s -> new UpdateWorkoutCommand.ExerciseSetCommand(
                        s.exerciseName(),
                        s.repetitions(),
                        s.weightKg(),
                        s.restSeconds()
                ))
                .toList();
        return new UpdateWorkoutCommand(userId, id, request.name(), request.description(), setCommands);
    }
}
