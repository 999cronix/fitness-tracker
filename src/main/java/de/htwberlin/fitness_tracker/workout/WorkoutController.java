package de.htwberlin.fitness_tracker.workout;

import de.htwberlin.fitness_tracker.user.CurrentUserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Schnittstelle fuer die Trainingseinheiten des angemeldeten Nutzers. */
@RestController
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final CurrentUserService currentUserService;

    public WorkoutController(WorkoutService workoutService, CurrentUserService currentUserService) {
        this.workoutService = workoutService;
        this.currentUserService = currentUserService;
    }

    /** @return die neuesten eigenen Einheiten mit ihren Saetzen, Status 200 */
    @GetMapping
    public List<WorkoutResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return workoutService.listFor(currentUserService.resolve(jwt));
    }

    /** @return die gespeicherte Einheit mit Status 201 */
    @PostMapping
    public ResponseEntity<WorkoutResponse> create(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody WorkoutRequest request) {
        WorkoutResponse created = workoutService.create(currentUserService.resolve(jwt), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** @return die geaenderte Einheit mit Status 200 */
    @PutMapping("/{id}")
    public WorkoutResponse update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @Valid @RequestBody WorkoutRequest request) {
        return workoutService.update(currentUserService.resolve(jwt), id, request);
    }

    /** @return 204 ohne Inhalt */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        workoutService.delete(currentUserService.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
