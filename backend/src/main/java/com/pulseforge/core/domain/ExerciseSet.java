package com.pulseforge.core.domain;

/**
 * Value Object representing a single exercise set within a workout.
 * Pure Java record with domain calculations (volume and estimated 1RM).
 */
public record ExerciseSet(
        String exerciseName,
        int repetitions,
        double weightKg,
        int restSeconds
) {
    public ExerciseSet {
        if (exerciseName == null || exerciseName.isBlank()) {
            throw new WorkoutValidationException("Exercise name must not be blank");
        }
        if (exerciseName.length() > 100) {
            throw new WorkoutValidationException("Exercise name must not exceed 100 characters");
        }
        if (repetitions <= 0) {
            throw new WorkoutValidationException("Repetitions must be greater than zero");
        }
        if (weightKg < 0) {
            throw new WorkoutValidationException("Weight cannot be negative");
        }
        if (restSeconds < 0) {
            throw new WorkoutValidationException("Rest time cannot be negative");
        }
    }

    /**
     * Total load volume lifted in this set (repetitions * weightKg).
     */
    public double volumeKg() {
        return Math.round(repetitions * weightKg * 100.0) / 100.0;
    }

    /**
     * Estimated One-Rep Max (1RM) using the Epley formula: weight * (1 + reps / 30).
     */
    public double estimatedOneRepMaxKg() {
        if (weightKg == 0) {
            return 0.0;
        }
        if (repetitions == 1) {
            return weightKg;
        }
        double epley = weightKg * (1.0 + (repetitions / 30.0));
        return Math.round(epley * 100.0) / 100.0;
    }
}
