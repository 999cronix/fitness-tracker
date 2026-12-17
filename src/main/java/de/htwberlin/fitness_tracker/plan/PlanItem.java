package de.htwberlin.fitness_tracker.plan;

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

/** Eine Position im Plan: Uebung und Satzanzahl. */
@Entity
@Table(name = "plan_item")
public class PlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private TrainingPlan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private int position;

    @Column(name = "set_count", nullable = false)
    private int setCount;

    public PlanItem(Exercise exercise, int position, int setCount) {
        this.exercise = exercise;
        this.position = position;
        this.setCount = setCount;
    }

    protected PlanItem() {
    }

    void assignTo(TrainingPlan owner) {
        this.plan = owner;
    }

    public Exercise getExercise() { return exercise; }

    public int getPosition() { return position; }

    public int getSetCount() { return setCount; }
}
