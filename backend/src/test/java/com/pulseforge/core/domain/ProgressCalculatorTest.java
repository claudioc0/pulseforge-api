package com.pulseforge.core.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProgressCalculator Domain Rules (PRs, Streak & 7-Day Volume)")
class ProgressCalculatorTest {

    @Test
    @DisplayName("should detect personal record only when 1RM exceeds historical maximum")
    void shouldDetectPersonalRecordsAccurately() {
        UUID userId = UUID.randomUUID();
        Instant twoDaysAgo = Instant.now().minus(2, ChronoUnit.DAYS);
        WorkoutSession pastSession = WorkoutSession.log(
                userId,
                UUID.randomUUID(),
                "Push A",
                2400,
                List.of(
                        new ExerciseSet("Supino Reto com Barra", 6, 85.0, 120),
                        new ExerciseSet("Desenvolvimento Militar", 8, 50.0, 120)
                ),
                twoDaysAgo
        );

        WorkoutSession newSession = WorkoutSession.log(
                userId,
                UUID.randomUUID(),
                "Push A",
                2400,
                List.of(
                        new ExerciseSet("Supino Reto com Barra", 6, 90.0, 120),
                        new ExerciseSet("Desenvolvimento Militar", 8, 47.5, 120)
                ),
                Instant.now()
        );

        List<PersonalRecord> prs = ProgressCalculator.detectPersonalRecords(newSession, List.of(pastSession));

        assertThat(prs).hasSize(1);
        PersonalRecord benchPr = prs.getFirst();
        assertThat(benchPr.exerciseName()).isEqualTo("Supino Reto com Barra");
        assertThat(benchPr.previousOneRepMaxKg()).isEqualTo(102.0);
        assertThat(benchPr.newOneRepMaxKg()).isEqualTo(108.0);
        assertThat(benchPr.improvementKg()).isEqualTo(6.0);
    }

    @Test
    @DisplayName("should compute consecutive day streak including yesterday when today has no workout yet")
    void shouldCalculateConsecutiveDayStreak() {
        UUID userId = UUID.randomUUID();
        LocalDate today = LocalDate.of(2026, 12, 3);
        Instant yesterday = today.minusDays(1).atStartOfDay(ZoneOffset.UTC).plusHours(12).toInstant();
        Instant twoDaysAgo = today.minusDays(2).atStartOfDay(ZoneOffset.UTC).plusHours(12).toInstant();
        Instant threeDaysAgo = today.minusDays(3).atStartOfDay(ZoneOffset.UTC).plusHours(12).toInstant();
        Instant tenDaysAgo = today.minusDays(10).atStartOfDay(ZoneOffset.UTC).plusHours(12).toInstant();

        List<ExerciseSet> sets = List.of(new ExerciseSet("Squat", 5, 100.0, 120));
        List<WorkoutSession> sessions = List.of(
                WorkoutSession.log(userId, null, "S1", 1800, sets, yesterday),
                WorkoutSession.log(userId, null, "S2", 1800, sets, twoDaysAgo),
                WorkoutSession.log(userId, null, "S3", 1800, sets, threeDaysAgo),
                WorkoutSession.log(userId, null, "S4", 1800, sets, tenDaysAgo)
        );

        int streak = ProgressCalculator.calculateCurrentStreakDays(sessions, today);
        assertThat(streak).isEqualTo(3);
    }
}
