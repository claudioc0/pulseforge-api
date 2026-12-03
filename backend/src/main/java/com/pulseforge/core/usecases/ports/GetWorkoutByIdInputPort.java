package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.Workout;

import java.util.UUID;

public interface GetWorkoutByIdInputPort {
    Workout execute(UUID userId, UUID id);
}
