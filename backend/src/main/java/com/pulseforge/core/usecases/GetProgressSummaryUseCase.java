package com.pulseforge.core.usecases;

import com.pulseforge.core.domain.ExerciseSet;
import com.pulseforge.core.domain.ProgressCalculator;
import com.pulseforge.core.domain.WorkoutSession;
import com.pulseforge.core.usecases.ports.GetProgressSummaryInputPort;
import com.pulseforge.core.usecases.ports.WorkoutSessionRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

public final class GetProgressSummaryUseCase implements GetProgressSummaryInputPort {

    private final WorkoutSessionRepository sessionRepository;

    public GetProgressSummaryUseCase(WorkoutSessionRepository sessionRepository) {
        this.sessionRepository = Objects.requireNonNull(sessionRepository, "sessionRepository must not be null");
    }

    @Override
    public ProgressSummary execute(UUID userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        Instant now = Instant.now();
        LocalDate todayUtc = LocalDate.ofInstant(now, ZoneOffset.UTC);

        List<WorkoutSession> allSessions = sessionRepository.findAllByUserIdOrderByCompletedAtDesc(userId);

        int streak = ProgressCalculator.calculateCurrentStreakDays(allSessions, todayUtc);
        double sevenDayVolume = ProgressCalculator.calculateLastSevenDaysVolumeKg(allSessions, now);

        Instant ninetyDaysAgo = now.minus(90, ChronoUnit.DAYS);
        List<LocalDate> activeDates = allSessions.stream()
                .filter(s -> !s.getCompletedAt().isBefore(ninetyDaysAgo))
                .map(s -> LocalDate.ofInstant(s.getCompletedAt(), ZoneOffset.UTC))
                .distinct()
                .sorted()
                .toList();

        Map<String, MutableRecord> map = new LinkedHashMap<>();
        for (WorkoutSession session : allSessions) {
            for (ExerciseSet set : session.getCompletedSets()) {
                String key = set.exerciseName().trim().toLowerCase(Locale.ROOT);
                MutableRecord rec = map.get(key);
                if (rec == null) {
                    map.put(key, new MutableRecord(
                            set.exerciseName(),
                            set.estimatedOneRepMaxKg(),
                            set.weightKg(),
                            1
                    ));
                } else {
                    rec.best1rm = Math.max(rec.best1rm, set.estimatedOneRepMaxKg());
                    rec.maxWeight = Math.max(rec.maxWeight, set.weightKg());
                    rec.setsCount += 1;
                }
            }
        }

        List<ExerciseBestRecord> leaderboard = map.values().stream()
                .map(r -> new ExerciseBestRecord(r.displayName, r.best1rm, r.maxWeight, r.setsCount))
                .sorted(Comparator.comparingDouble(ExerciseBestRecord::bestOneRepMaxKg).reversed())
                .toList();

        List<WorkoutSession> recent = allSessions.stream().limit(10).toList();

        return new ProgressSummary(
                streak,
                sevenDayVolume,
                allSessions.size(),
                activeDates,
                leaderboard,
                recent
        );
    }

    private static final class MutableRecord {
        final String displayName;
        double best1rm;
        double maxWeight;
        int setsCount;

        MutableRecord(String displayName, double best1rm, double maxWeight, int setsCount) {
            this.displayName = displayName;
            this.best1rm = best1rm;
            this.maxWeight = maxWeight;
            this.setsCount = setsCount;
        }
    }
}
