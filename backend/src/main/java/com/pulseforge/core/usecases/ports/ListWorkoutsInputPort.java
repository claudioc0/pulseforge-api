package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.PageQuery;
import com.pulseforge.core.domain.PageResult;
import com.pulseforge.core.domain.Workout;

public interface ListWorkoutsInputPort {
    PageResult<Workout> execute(PageQuery pageQuery);
}
