package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.usecases.ports.GetProgressSummaryInputPort;
import com.pulseforge.infrastructure.delivery.dto.ProgressSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Progress Analytics", description = "Métricas de consistência, ofensiva (streak), volume semanal e leaderboard histórico de 1RM")
public class AnalyticsController {

    private final GetProgressSummaryInputPort getProgressSummaryInputPort;

    public AnalyticsController(GetProgressSummaryInputPort getProgressSummaryInputPort) {
        this.getProgressSummaryInputPort = getProgressSummaryInputPort;
    }

    @GetMapping("/summary")
    @Operation(summary = "Retorna resumo consolidado de consistência, volume e recordes do atleta autenticado")
    public ResponseEntity<ProgressSummaryResponse> getSummary(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.ok(ProgressSummaryResponse.from(getProgressSummaryInputPort.execute(userId)));
    }
}
