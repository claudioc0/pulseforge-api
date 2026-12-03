package com.pulseforge.core.usecases.ports;

import java.util.UUID;

public interface DeleteWorkoutInputPort {
    void execute(UUID userId, UUID id);
}
