package com.pulseforge.core.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Workout & ExerciseSet Domain Rules")
class WorkoutDomainTest {

    @Test
    @DisplayName("should calculate set volume and Epley 1RM accurately")
    void shouldCalculateSetMetricsAccurately() {
        ExerciseSet set = new ExerciseSet("Supino Reto", 10, 90.0, 120);

        assertThat(set.volumeKg()).isEqualTo(900.0);
        // Epley: 90 * (1 + 10/30) = 90 * 1.3333... = 120.0
        assertThat(set.estimatedOneRepMaxKg()).isEqualTo(120.0);
    }

    @Test
    @DisplayName("should return exact weight as 1RM when repetitions is 1 and 0 when bodyweight")
    void shouldHandleEdgeCasesInOneRepMax() {
        ExerciseSet singleRep = new ExerciseSet("Terra", 1, 180.0, 180);
        ExerciseSet bodyweight = new ExerciseSet("Barra Fixa", 12, 0.0, 90);

        assertThat(singleRep.estimatedOneRepMaxKg()).isEqualTo(180.0);
        assertThat(bodyweight.estimatedOneRepMaxKg()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("should aggregate total workout volume and rest time and support immutable updates")
    void shouldAggregateMetricsAndSupportImmutableUpdate() {
        Workout original = Workout.create(
                "  Upper Body  ",
                "  Heavy session  ",
                List.of(
                        new ExerciseSet("Bench Press", 8, 80.0, 120),
                        new ExerciseSet("Barbell Row", 10, 70.0, 90)
                )
        );

        assertThat(original.getName()).isEqualTo("Upper Body");
        assertThat(original.getDescription()).isEqualTo("Heavy session");
        assertThat(original.totalVolumeKg()).isEqualTo(1340.0);
        assertThat(original.totalRestSeconds()).isEqualTo(210);

        Workout updated = original.update(
                "Upper Body V2",
                "Deload week",
                List.of(new ExerciseSet("Bench Press", 8, 60.0, 90))
        );

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated.getCreatedAt()).isEqualTo(original.getCreatedAt());
        assertThat(updated.getName()).isEqualTo("Upper Body V2");
        assertThat(updated.totalVolumeKg()).isEqualTo(480.0);
        // Original remains unchanged
        assertThat(original.getSets()).hasSize(2);
    }

    @Test
    @DisplayName("should reject invalid ExerciseSet parameters")
    void shouldRejectInvalidSetParameters() {
        assertThatExceptionOfType(WorkoutValidationException.class)
                .isThrownBy(() -> new ExerciseSet("Squat", 0, 100.0, 90));
        assertThatExceptionOfType(WorkoutValidationException.class)
                .isThrownBy(() -> new ExerciseSet("Squat", 5, -10.0, 90));
        assertThatExceptionOfType(WorkoutValidationException.class)
                .isThrownBy(() -> new ExerciseSet("Squat", 5, 100.0, -5));
    }
}
