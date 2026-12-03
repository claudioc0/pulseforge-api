package com.pulseforge.infrastructure.delivery.dto;

import com.pulseforge.core.domain.WorkoutSession;
import com.pulseforge.core.usecases.ports.GetProgressSummaryInputPort.ExerciseBestRecord;
import com.pulseforge.core.usecases.ports.GetProgressSummaryInputPort.ProgressSummary;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProgressSummaryResponse(
        int currentStreakDays,
        double lastSevenDaysVolumeKg,
        int totalSessionsCompleted,
        List<LocalDate> activeDatesLast90Days,
        List<LeaderboardEntryResponse> leaderboard,
        List<SessionItemResponse> recentSessions
) {
    public static ProgressSummaryResponse from(ProgressSummary summary) {
        List<LeaderboardEntryResponse> leaderboard = summary.leaderboard().stream()
                .map(LeaderboardEntryResponse::from)
                .toList();
        List<SessionItemResponse> recent = summary.recentSessions().stream()
                .map(SessionItemResponse::from)
                .toList();

        return new ProgressSummaryResponse(
                summary.currentStreakDays(),
                summary.lastSevenDaysVolumeKg(),
                summary.totalSessionsCompleted(),
                summary.activeDatesLast90Days(),
                leaderboard,
                recent
        );
    }

    public record LeaderboardEntryResponse(
            String exerciseName,
            double bestOneRepMaxKg,
            double maxWeightKg,
            int totalSetsLogged
    ) {
        public static LeaderboardEntryResponse from(ExerciseBestRecord r) {
            return new LeaderboardEntryResponse(
                    r.exerciseName(),
                    r.bestOneRepMaxKg(),
                    r.maxWeightKg(),
                    r.totalSetsLogged()
            );
        }
    }

    public record SessionItemResponse(
            UUID id,
            UUID workoutId,
            String workoutName,
            int durationSeconds,
            double totalVolumeKg,
            int setsCount,
            Instant completedAt
    ) {
        public static SessionItemResponse from(WorkoutSession s) {
            return new SessionItemResponse(
                    s.getId(),
                    s.getWorkoutId(),
                    s.getWorkoutName(),
                    s.getDurationSeconds(),
                    s.totalVolumeKg(),
                    s.getCompletedSets().size(),
                    s.getCompletedAt()
            );
        }
    }
}
