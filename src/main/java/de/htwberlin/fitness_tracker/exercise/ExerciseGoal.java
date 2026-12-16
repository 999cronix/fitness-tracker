package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.AppUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Der Wiederholungsbereich, den ein Nutzer fuer eine Uebung selbst gewaehlt hat. */
@Entity
@Table(name = "exercise_goal")
public class ExerciseGoal {

    /** Gilt, solange der Nutzer nichts anderes gewaehlt hat. */
    public static final int DEFAULT_REPS_MIN = 8;
    public static final int DEFAULT_REPS_MAX = 12;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(name = "reps_min", nullable = false)
    private int repsMin;

    @Column(name = "reps_max", nullable = false)
    private int repsMax;

    public ExerciseGoal(AppUser user, Exercise exercise, int repsMin, int repsMax) {
        this.user = user;
        this.exercise = exercise;
        this.repsMin = repsMin;
        this.repsMax = repsMax;
    }

    protected ExerciseGoal() {
    }

    public void changeRange(int min, int max) {
        this.repsMin = min;
        this.repsMax = max;
    }

    public Exercise getExercise() { return exercise; }

    public int getRepsMin() { return repsMin; }

    public int getRepsMax() { return repsMax; }
}
