package de.htwberlin.fitness_tracker.workout;

import java.time.LocalDate;
import java.util.List;

/** Eine Trainingseinheit, wie sie das Frontend bekommt. Der Besitzer wird nicht mitgeschickt. */
public record WorkoutResponse(Long id, LocalDate date, String note, List<SetResponse> sets) {

    /** Ein Satz mit Name der Uebung, damit das Frontend nicht nachschlagen muss. */
    public record SetResponse(
            Long id, int setNumber, Long exerciseId, String exerciseName, double weightKg, int reps,
            boolean warmup) {

        static SetResponse from(WorkoutSet set) {
            return new SetResponse(set.getId(), set.getSetNumber(), set.getExercise().getId(),
                    set.getExercise().getName(), set.getWeightKg(), set.getReps(),
                    set.isWarmup());
        }
    }

    static WorkoutResponse from(Workout workout) {
        return new WorkoutResponse(workout.getId(), workout.getDate(), workout.getNote(),
                workout.getSets().stream().map(SetResponse::from).toList());
    }
}
