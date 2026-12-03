package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.WorkoutSession;

import java.time.Instant;
import java.util.List;

public interface WorkoutSessionRepository {
    WorkoutSession save(WorkoutSession session);

    List<WorkoutSession> findAllOrderByCompletedAtDesc();

    List<WorkoutSession> findSince(Instant since);
}
