package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.exercise.Exercise;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Ein Satz: eine Uebung mit Gewicht und Wiederholungen, als Teil einer Trainingseinheit. */
@Entity
@Table(name = "workout_set")
public class WorkoutSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id", nullable = false)
    private Workout workout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    /** Reihenfolge innerhalb der Einheit, beginnend bei 1. */
    @Column(name = "set_number", nullable = false)
    private int setNumber;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    @Column(nullable = false)
    private int reps;

    /** Aufwaermsaetze zaehlen spaeter nicht ins Volumen und nicht in die Empfehlung. */
    @Column(name = "is_warmup", nullable = false)
    private boolean warmup;

    public WorkoutSet(Exercise exercise, int setNumber, double weightKg, int reps, boolean warmup) {
        this.exercise = exercise;
        this.setNumber = setNumber;
        this.weightKg = weightKg;
        this.reps = reps;
        this.warmup = warmup;
    }

    protected WorkoutSet() {
    }

    void attachTo(Workout owner) {
        this.workout = owner;
    }

    public Long getId() { return id; }

    public Exercise getExercise() { return exercise; }

    public int getSetNumber() { return setNumber; }

    public double getWeightKg() { return weightKg; }

    public int getReps() { return reps; }

    public boolean isWarmup() { return warmup; }
}
