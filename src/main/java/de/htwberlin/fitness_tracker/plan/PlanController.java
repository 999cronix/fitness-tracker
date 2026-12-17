package de.htwberlin.fitness_tracker.plan;

import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.user.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Routen fuer Trainingsplaene. */
@RestController
@RequestMapping("/plans")
public class PlanController {

    public record Name(@NotBlank @Size(max = 100) String name) {
    }

    private final PlanService planService;
    private final CurrentUserService currentUserService;

    public PlanController(PlanService planService, CurrentUserService currentUserService) {
        this.planService = planService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<PlanResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return planService.list(user(jwt));
    }

    @GetMapping("/{id}")
    public PlanResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return planService.get(user(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlanRequest request) {
        return planService.create(user(jwt), request);
    }

    @PutMapping("/{id}")
    public PlanResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody PlanRequest request) {
        return planService.update(user(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        planService.delete(user(jwt), id);
    }

    @PostMapping("/from-workout/{workoutId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanResponse fromWorkout(@AuthenticationPrincipal Jwt jwt, @PathVariable Long workoutId,
            @Valid @RequestBody Name body) {
        return planService.createFromWorkout(user(jwt), workoutId, body.name());
    }

    @GetMapping("/{id}/start")
    public PlanStart start(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return planService.start(user(jwt), id);
    }

    private AppUser user(Jwt jwt) {
        return currentUserService.resolve(jwt);
    }
}
