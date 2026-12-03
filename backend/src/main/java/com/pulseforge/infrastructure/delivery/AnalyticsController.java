package com.pulseforge.infrastructure.delivery;

import com.pulseforge.core.usecases.ports.GetProgressSummaryInputPort;
import com.pulseforge.infrastructure.delivery.dto.ProgressSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Progress Analytics", description = "Métricas de consistência, ofensiva (streak), volume semanal e leaderboard histórico de 1RM")
public class AnalyticsController {

    private final GetProgressSummaryInputPort getProgressSummaryInputPort;

    public AnalyticsController(GetProgressSummaryInputPort getProgressSummaryInputPort) {
        this.getProgressSummaryInputPort = getProgressSummaryInputPort;
    }

    @GetMapping("/summary")
    @Operation(summary = "Retorna resumo consolidado de consistência de 90 dias, volume de 7 dias, streak e recordes históricos")
    public ResponseEntity<ProgressSummaryResponse> getSummary() {
        return ResponseEntity.ok(ProgressSummaryResponse.from(getProgressSummaryInputPort.execute()));
    }
}
