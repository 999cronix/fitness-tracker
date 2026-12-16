package de.htwberlin.fitness_tracker.recommendation;

import de.htwberlin.fitness_tracker.user.CurrentUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Route fuer die Empfehlung zu einer Uebung. */
@RestController
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final CurrentUserService currentUserService;

    public RecommendationController(RecommendationService recommendationService,
            CurrentUserService currentUserService) {
        this.recommendationService = recommendationService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/exercises/{id}/recommendation")
    public Recommendation recommend(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return recommendationService.recommend(currentUserService.resolve(jwt), id);
    }
}
