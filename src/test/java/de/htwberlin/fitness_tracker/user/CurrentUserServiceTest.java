package de.htwberlin.fitness_tracker.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

/** Unit-Test ohne Spring und Datenbank: Das Repository ist ein Mock. */
class CurrentUserServiceTest {

    private static final Instant JETZT = Instant.parse("2026-12-07T10:00:00Z");

    private final AppUserRepository repository = mock(AppUserRepository.class);
    private final CurrentUserService service =
            new CurrentUserService(repository, Clock.fixed(JETZT, ZoneOffset.UTC));

    private static Jwt token(String subject) {
        return Jwt.withTokenValue("t").header("alg", "none").subject("e-mail").claim("uid", subject).build();
    }

    @Test
    void vorhandenerNutzerWirdZurueckgegebenOhneNeuAnzulegen() {
        AppUser alice = new AppUser("alice", JETZT);
        when(repository.findByAuthSubject("alice")).thenReturn(Optional.of(alice));

        assertThat(service.resolve(token("alice"))).isSameAs(alice);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void neuerNutzerWirdMitZeitpunktAngelegt() {
        when(repository.findByAuthSubject("bob")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        AppUser bob = service.resolve(token("bob"));

        assertThat(bob.getAuthSubject()).isEqualTo("bob");
        assertThat(bob.getCreatedAt()).isEqualTo(JETZT);
    }

    @Test
    void gleichzeitigAngelegterNutzerWirdNachgeladen() {
        AppUser bob = new AppUser("bob", JETZT);
        when(repository.findByAuthSubject("bob")).thenReturn(Optional.empty(), Optional.of(bob));
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("doppelt"));

        assertThat(service.resolve(token("bob"))).isSameAs(bob);
    }

    @Test
    void oktaUidHatVorrangVorDemSubject() {
        // Okta schreibt die E-Mail ins Subject; die feste Nutzer-ID steht im Claim "uid"
        Jwt okta = Jwt.withTokenValue("t").header("alg", "none")
                .subject("justin@example.test").claim("uid", "00uFESTEID").build();
        when(repository.findByAuthSubject("00uFESTEID")).thenReturn(Optional.empty());
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        assertThat(service.resolve(okta).getAuthSubject()).isEqualTo("00uFESTEID");
        verify(repository, never()).findByAuthSubject("justin@example.test");
    }

    @Test
    void tokenOhneUidWirdMit401Abgelehnt() {
        // Kein Rueckfall auf das Subject: Ohne feste Okta-ID gibt es kein Konto
        Jwt ohneUid = Jwt.withTokenValue("t").header("alg", "none").subject("justin@example.test").build();

        assertThatThrownBy(() -> service.resolve(ohneUid))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void leereUidWirdMit401Abgelehnt() {
        Jwt leer = Jwt.withTokenValue("t").header("alg", "none")
                .subject("justin@example.test").claim("uid", " ").build();

        assertThatThrownBy(() -> service.resolve(leer))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void zuLangeNutzerIdWirdMit401Abgelehnt() {
        Jwt zuLang = token("x".repeat(CurrentUserService.MAX_SUBJECT_LENGTH + 1));

        assertThatThrownBy(() -> service.resolve(zuLang))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }
}
