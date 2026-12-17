package de.htwberlin.fitness_tracker.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Einstellungen des angemeldeten Nutzers. */
@RestController
@RequestMapping("/me/settings")
public class SettingsController {

    /** Wochenziel: 1 bis 7 Trainings. */
    public record Settings(@NotNull @Min(1) @Max(7) Integer weeklyGoal) {
    }

    private final CurrentUserService currentUserService;
    private final AppUserRepository repository;

    public SettingsController(CurrentUserService currentUserService, AppUserRepository repository) {
        this.currentUserService = currentUserService;
        this.repository = repository;
    }

    @GetMapping
    public Settings get(@AuthenticationPrincipal Jwt jwt) {
        return new Settings(currentUserService.resolve(jwt).getWeeklyGoal());
    }

    @PutMapping
    public Settings save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Settings settings) {
        AppUser user = currentUserService.resolve(jwt);
        user.changeWeeklyGoal(settings.weeklyGoal());
        return new Settings(repository.save(user).getWeeklyGoal());
    }
}
