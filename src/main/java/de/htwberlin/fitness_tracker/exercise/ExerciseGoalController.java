package de.htwberlin.fitness_tracker.exercise;

import de.htwberlin.fitness_tracker.user.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Wiederholungsbereich je Uebung. */
@RestController
@RequestMapping("/exercises/{id}/goal")
public class ExerciseGoalController {

    private final ExerciseGoalService goalService;
    private final CurrentUserService currentUserService;

    public ExerciseGoalController(ExerciseGoalService goalService, CurrentUserService currentUserService) {
        this.goalService = goalService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public GoalResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return goalService.get(currentUserService.resolve(jwt), id);
    }

    @PutMapping
    public GoalResponse save(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody GoalRequest request) {
        return goalService.save(currentUserService.resolve(jwt), id, request);
    }

    /** @return 204, danach gilt wieder der Standard */
    @DeleteMapping
    public ResponseEntity<Void> reset(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        goalService.reset(currentUserService.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
