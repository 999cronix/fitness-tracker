package de.htwberlin.fitness_tracker.config;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Oeffentliche Route ohne Daten. Das Frontend ruft sie beim Start auf, um den schlafenden Server zu wecken. */
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
