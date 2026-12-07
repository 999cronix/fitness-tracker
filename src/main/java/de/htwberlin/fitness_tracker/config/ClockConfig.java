package de.htwberlin.fitness_tracker.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Stellt die Uhr bereit. In Tests laesst sie sich durch eine feste Uhr ersetzen. */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
