package de.htwberlin.fitness_tracker.config;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Minimaler Controller, damit die Filter-Tests ohne Datenbank und Login laufen. Nicht im Produktionscode. */
@RestController
class FilterTestController {

    @GetMapping("/ping")
    String ping() {
        return "pong";
    }

    @PostMapping("/ping")
    Map<String, Object> echo(@RequestBody Map<String, Object> body) {
        return body;
    }
}
