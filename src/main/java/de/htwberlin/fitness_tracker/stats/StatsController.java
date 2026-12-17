package de.htwberlin.fitness_tracker.stats;

import de.htwberlin.fitness_tracker.user.AppUser;
import de.htwberlin.fitness_tracker.user.CurrentUserService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Auswertungen fuer die Fortschritts- und Startseite (Spezifikation D4). */
@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;
    private final CurrentUserService currentUserService;

    public StatsController(StatsService statsService, CurrentUserService currentUserService) {
        this.statsService = statsService;
        this.currentUserService = currentUserService;
    }

    public record Weeks<T>(List<T> weeks) {
    }

    public record Points(List<E1rmPoint> points) {
    }

    @GetMapping("/volume")
    public Weeks<WeekVolume> volume(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Long exerciseId, @RequestParam(defaultValue = "12") int weeks) {
        return new Weeks<>(statsService.volume(user(jwt), exerciseId, weeks));
    }

    @GetMapping("/frequency")
    public Weeks<WeekWorkouts> frequency(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Long exerciseId, @RequestParam(defaultValue = "12") int weeks) {
        return new Weeks<>(statsService.frequency(user(jwt), exerciseId, weeks));
    }

    @GetMapping("/e1rm")
    public Points e1rm(@AuthenticationPrincipal Jwt jwt,
            @RequestParam Long exerciseId, @RequestParam(defaultValue = "12") int weeks) {
        return new Points(statsService.e1rm(user(jwt), exerciseId, weeks));
    }

    @GetMapping("/summary")
    public Summary summary(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) Long exerciseId) {
        return statsService.summary(user(jwt), exerciseId);
    }

    private AppUser user(Jwt jwt) {
        return currentUserService.resolve(jwt);
    }
}
