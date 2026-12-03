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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workouts")
@Tag(name = "Workouts", description = "Gestão de fichas/sessões de treino e métricas de sobrecarga")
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
    @Operation(summary = "Cria um novo treino", responses = {
            @ApiResponse(responseCode = "201", description = "Treino criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos (ProblemDetail)")
    })
    public ResponseEntity<WorkoutResponse> createWorkout(@RequestBody @Valid CreateWorkoutRequest request) {
        CreateWorkoutCommand command = toCreateCommand(request);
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
    @Operation(summary = "Lista treinos de forma paginada (ordenados do mais recente ao mais antigo)")
    public ResponseEntity<PageResponse<WorkoutResponse>> listWorkouts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageResult<Workout> result = listWorkoutsInputPort.execute(new PageQuery(page, size));
        return ResponseEntity.ok(PageResponse.from(result, WorkoutResponse::from));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um treino pelo seu identificador UUID", responses = {
            @ApiResponse(responseCode = "200", description = "Treino encontrado"),
            @ApiResponse(responseCode = "404", description = "Treino não encontrado (ProblemDetail)")
    })
    public ResponseEntity<WorkoutResponse> getWorkoutById(@PathVariable UUID id) {
        Workout workout = getWorkoutByIdInputPort.execute(id);
        return ResponseEntity.ok(WorkoutResponse.from(workout));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza completamente um treino existente", responses = {
            @ApiResponse(responseCode = "200", description = "Treino atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Treino não encontrado (ProblemDetail)")
    })
    public ResponseEntity<WorkoutResponse> updateWorkout(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateWorkoutRequest request
    ) {
        UpdateWorkoutCommand command = toUpdateCommand(id, request);
        Workout updated = updateWorkoutInputPort.execute(command);
        return ResponseEntity.ok(WorkoutResponse.from(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um treino existente", responses = {
            @ApiResponse(responseCode = "204", description = "Treino removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Treino não encontrado (ProblemDetail)")
    })
    public ResponseEntity<Void> deleteWorkout(@PathVariable UUID id) {
        deleteWorkoutInputPort.execute(id);
        return ResponseEntity.noContent().build();
    }

    private CreateWorkoutCommand toCreateCommand(CreateWorkoutRequest request) {
        List<CreateWorkoutCommand.ExerciseSetCommand> setCommands = request.sets().stream()
                .map(s -> new CreateWorkoutCommand.ExerciseSetCommand(
                        s.exerciseName(),
                        s.repetitions(),
                        s.weightKg(),
                        s.restSeconds()
                ))
                .toList();
        return new CreateWorkoutCommand(request.name(), request.description(), setCommands);
    }

    private UpdateWorkoutCommand toUpdateCommand(UUID id, UpdateWorkoutRequest request) {
        List<UpdateWorkoutCommand.ExerciseSetCommand> setCommands = request.sets().stream()
                .map(s -> new UpdateWorkoutCommand.ExerciseSetCommand(
                        s.exerciseName(),
                        s.repetitions(),
                        s.weightKg(),
                        s.restSeconds()
                ))
                .toList();
        return new UpdateWorkoutCommand(id, request.name(), request.description(), setCommands);
    }
}
