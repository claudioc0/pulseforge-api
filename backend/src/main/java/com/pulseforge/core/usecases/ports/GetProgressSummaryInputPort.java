package com.pulseforge.core.usecases.ports;

import com.pulseforge.core.domain.WorkoutSession;

import java.time.LocalDate;
import java.util.List;

public interface GetProgressSummaryInputPort {

    ProgressSummary execute();

    record ProgressSummary(
            int currentStreakDays,
            double lastSevenDaysVolumeKg,
            int totalSessionsCompleted,
            List<LocalDate> activeDatesLast90Days,
            List<ExerciseBestRecord> leaderboard,
            List<WorkoutSession> recentSessions
    ) {}

    record ExerciseBestRecord(
            String exerciseName,
            double bestOneRepMaxKg,
            double maxWeightKg,
            int totalSetsLogged
    ) {}
}
