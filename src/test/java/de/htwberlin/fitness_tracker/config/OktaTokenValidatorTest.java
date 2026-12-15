package de.htwberlin.fitness_tracker.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

/** Nur Tokens unserer eigenen Okta-App mit fester Nutzer-ID werden angenommen. */
class OktaTokenValidatorTest {

    private static final String UNSERE_APP = "0oaUNSEREAPP";

    private final OktaTokenValidator validator = new OktaTokenValidator(UNSERE_APP);

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("t").header("alg", "none").subject("justin@example.test");
    }

    @Test
    void tokenUnsererAppMitUidIstGueltig() {
        Jwt jwt = token().claim("uid", "00uFESTEID").claim("cid", UNSERE_APP).build();

        assertThat(validator.validate(jwt).hasErrors()).isFalse();
    }

    @Test
    void tokenEinerAnderenAppWirdAbgelehnt() {
        // z. B. eine Machine-to-Machine-App auf demselben Okta-Server
        Jwt jwt = token().claim("uid", "00uFESTEID").claim("cid", "0oaANDEREAPP").build();

        assertThat(validator.validate(jwt).hasErrors()).isTrue();
    }

    @Test
    void tokenOhneClientIdWirdAbgelehnt() {
        Jwt jwt = token().claim("uid", "00uFESTEID").build();

        assertThat(validator.validate(jwt).hasErrors()).isTrue();
    }

    @Test
    void tokenOhneUidWirdAbgelehnt() {
        Jwt jwt = token().claim("cid", UNSERE_APP).build();

        assertThat(validator.validate(jwt).hasErrors()).isTrue();
    }

    @Test
    void tokenMitLeererUidWirdAbgelehnt() {
        Jwt jwt = token().claim("uid", " ").claim("cid", UNSERE_APP).build();

        assertThat(validator.validate(jwt).hasErrors()).isTrue();
    }
}
