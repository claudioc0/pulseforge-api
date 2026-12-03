package com.pulseforge.core.domain;

/**
 * Value Object representing a personal record broken during a completed workout session.
 */
public record PersonalRecord(
        String exerciseName,
        double previousOneRepMaxKg,
        double newOneRepMaxKg,
        double weightKg,
        int repetitions
) {
    public double improvementKg() {
        return Math.round((newOneRepMaxKg - previousOneRepMaxKg) * 100.0) / 100.0;
    }
}
