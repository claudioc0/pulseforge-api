package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;

import java.util.UUID;

public interface ListWorkoutsInputPort {
    PageResult<Workout> execute(UUID userId, PageQuery pageQuery);
}
