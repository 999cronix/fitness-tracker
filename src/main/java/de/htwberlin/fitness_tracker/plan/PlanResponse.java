package de.htwberlin.fitness_tracker.plan;

import java.util.List;

/** Ein Plan, wie ihn das Frontend bekommt. */
public record PlanResponse(Long id, String name, List<Item> items) {

    public record Item(Long exerciseId, String exerciseName, int position, int sets) {
    }

    static PlanResponse from(TrainingPlan plan) {
        return new PlanResponse(plan.getId(), plan.getName(), plan.getItems().stream()
                .map(i -> new Item(i.getExercise().getId(), i.getExercise().getName(),
                        i.getPosition(), i.getSetCount()))
                .toList());
    }
}
