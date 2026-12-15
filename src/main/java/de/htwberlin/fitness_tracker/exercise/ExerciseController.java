package de.htwberlin.fitness_tracker.exercise;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Schnittstelle fuer den Uebungskatalog des angemeldeten Nutzers. */
@RestController
@RequestMapping("/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final CurrentUserService currentUserService;

    public ExerciseController(ExerciseService exerciseService, CurrentUserService currentUserService) {
        this.exerciseService = exerciseService;
        this.currentUserService = currentUserService;
    }

    /** @return Standarduebungen und eigene Uebungen mit Status 200 */
    @GetMapping
    public List<ExerciseResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return exerciseService.listFor(currentUserService.resolve(jwt));
    }

    /** @return die neue Uebung mit Status 201 */
    @PostMapping
    public ResponseEntity<ExerciseResponse> create(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ExerciseRequest request) {
        ExerciseResponse created = exerciseService.create(currentUserService.resolve(jwt), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** @return 204 ohne Inhalt */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        exerciseService.delete(currentUserService.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
