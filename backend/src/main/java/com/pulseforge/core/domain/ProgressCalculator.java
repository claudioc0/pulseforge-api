package com.pulseforge.core.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Pure domain service computing progressive overload metrics, personal records (PRs),
 * weekly volume lifted, and training day streaks from executed workout sessions.
 */
public final class ProgressCalculator {

    private ProgressCalculator() {}

    /**
     * Detects new Personal Records (PRs) achieved in {@code currentSession} compared
     * against all {@code previousSessions}, keyed by case-insensitive exercise name.
     */
    public static List<PersonalRecord> detectPersonalRecords(
            WorkoutSession currentSession,
            List<WorkoutSession> previousSessions
    ) {
        Objects.requireNonNull(currentSession, "currentSession must not be null");
        Objects.requireNonNull(previousSessions, "previousSessions must not be null");

        Map<String, Double> historicalBest = new HashMap<>();
        for (WorkoutSession past : previousSessions) {
            if (past.getId().equals(currentSession.getId())) {
                continue;
            }
            for (ExerciseSet set : past.getCompletedSets()) {
                String key = normalize(set.exerciseName());
                historicalBest.merge(key, set.estimatedOneRepMaxKg(), Math::max);
            }
        }

        // Find best set per exercise in the current session
        Map<String, ExerciseSet> sessionBestSets = new LinkedHashMap<>();
        for (ExerciseSet set : currentSession.getCompletedSets()) {
            if (set.estimatedOneRepMaxKg() <= 0) {
                continue;
            }
            String key = normalize(set.exerciseName());
            ExerciseSet existing = sessionBestSets.get(key);
            if (existing == null || set.estimatedOneRepMaxKg() > existing.estimatedOneRepMaxKg()) {
                sessionBestSets.put(key, set);
            }
        }

        List<PersonalRecord> records = new ArrayList<>();
        for (Map.Entry<String, ExerciseSet> entry : sessionBestSets.entrySet()) {
            double previousMax = historicalBest.getOrDefault(entry.getKey(), 0.0);
            ExerciseSet candidate = entry.getValue();
            if (candidate.estimatedOneRepMaxKg() > previousMax) {
                records.add(new PersonalRecord(
                        candidate.exerciseName(),
                        previousMax,
                        candidate.estimatedOneRepMaxKg(),
                        candidate.weightKg(),
                        candidate.repetitions()
                ));
            }
        }
        return List.copyOf(records);
    }

    /**
     * Computes consecutive active training days up to {@code referenceDate} (today or yesterday).
     */
    public static int calculateCurrentStreakDays(List<WorkoutSession> sessions, LocalDate referenceDate) {
        if (sessions == null || sessions.isEmpty()) {
            return 0;
        }
        Set<LocalDate> activeDates = new HashSet<>();
        for (WorkoutSession s : sessions) {
            activeDates.add(LocalDate.ofInstant(s.getCompletedAt(), ZoneOffset.UTC));
        }

        LocalDate cursor = referenceDate;
        if (!activeDates.contains(cursor)) {
            cursor = cursor.minusDays(1);
            if (!activeDates.contains(cursor)) {
                return 0;
            }
        }

        int streak = 0;
        while (activeDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    /**
     * Computes total volume (kg) lifted in sessions completed within the last 7 days.
     */
    public static double calculateLastSevenDaysVolumeKg(List<WorkoutSession> sessions, Instant now) {
        Instant cutoff = now.minus(7, ChronoUnit.DAYS);
        double sum = sessions.stream()
                .filter(s -> !s.getCompletedAt().isBefore(cutoff))
                .mapToDouble(WorkoutSession::totalVolumeKg)
                .sum();
        return Math.round(sum * 100.0) / 100.0;
    }

    private static String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
