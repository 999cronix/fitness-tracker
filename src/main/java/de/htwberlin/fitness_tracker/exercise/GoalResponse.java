package de.htwberlin.fitness_tracker.exercise;

/** Der Wiederholungsbereich eines Nutzers fuer eine Uebung. custom ist false beim Standard. */
public record GoalResponse(int repsMin, int repsMax, boolean custom) {

    static final GoalResponse DEFAULT =
            new GoalResponse(ExerciseGoal.DEFAULT_REPS_MIN, ExerciseGoal.DEFAULT_REPS_MAX, false);

    static GoalResponse from(ExerciseGoal goal) {
        return new GoalResponse(goal.getRepsMin(), goal.getRepsMax(), true);
    }
}
