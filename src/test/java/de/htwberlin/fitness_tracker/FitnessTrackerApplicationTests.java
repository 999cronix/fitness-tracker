package de.htwberlin.fitness_tracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class FitnessTrackerApplicationTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void contextLaedtUndFlywayLegtStandarduebungenAn() {
        // Hibernate (ddl-auto=validate) hat beim Start geprueft, dass Schema und Entities zusammenpassen
        Integer standard = jdbc.queryForObject("SELECT COUNT(*) FROM exercise WHERE owner_id IS NULL", Integer.class);
        assertThat(standard).isEqualTo(16);
    }
}
