package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.WorkoutSession;

import java.util.List;
import java.util.UUID;

public interface WorkoutSessionRepository {
    WorkoutSession save(WorkoutSession session);

    List<WorkoutSession> findAllByUserIdOrderByCompletedAtDesc(UUID userId);
}
