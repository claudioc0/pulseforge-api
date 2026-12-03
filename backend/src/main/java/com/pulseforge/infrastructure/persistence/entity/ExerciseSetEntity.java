package com.pulseforge.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exercise_sets")
public class ExerciseSetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "set_order", nullable = false)
    private int setOrder;

    @Column(name = "exercise_name", nullable = false, length = 100)
    private String exerciseName;

    @Column(nullable = false)
    private int repetitions;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    @Column(name = "rest_seconds", nullable = false)
    private int restSeconds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_id", nullable = false)
    private WorkoutEntity workout;

    public ExerciseSetEntity() {}

    public ExerciseSetEntity(int setOrder, String exerciseName, int repetitions, double weightKg, int restSeconds) {
        this.setOrder = setOrder;
        this.exerciseName = exerciseName;
        this.repetitions = repetitions;
        this.weightKg = weightKg;
        this.restSeconds = restSeconds;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getSetOrder() { return setOrder; }
    public void setSetOrder(int setOrder) { this.setOrder = setOrder; }
    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }
    public int getRepetitions() { return repetitions; }
    public void setRepetitions(int repetitions) { this.repetitions = repetitions; }
    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }
    public int getRestSeconds() { return restSeconds; }
    public void setRestSeconds(int restSeconds) { this.restSeconds = restSeconds; }
    public WorkoutEntity getWorkout() { return workout; }
    public void setWorkout(WorkoutEntity workout) { this.workout = workout; }
}
