package de.htwberlin.fitness_tracker.recommendation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Stellt die Rechenklasse mit den Standardwerten bereit. */
@Configuration
public class RecommendationConfig {

    @Bean
    public RecommendationCalculator recommendationCalculator() {
        return new RecommendationCalculator(RecommendationSettings.DEFAULT);
    }
}
