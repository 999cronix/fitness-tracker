package de.htwberlin.fitness_tracker.user;

import java.time.Clock;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Findet zum Token der Anfrage den passenden Nutzer in der Datenbank und legt ihn beim ersten Mal an.
 */
@Service
public class CurrentUserService {

    /** Laenge der Spalte auth_subject; laengere IDs werden abgelehnt statt abgeschnitten. */
    static final int MAX_SUBJECT_LENGTH = 255;

    /** Claim mit Oktas unveraenderlicher Nutzer-ID (z. B. 00u1abc...). */
    static final String OKTA_USER_ID_CLAIM = "uid";

    private final AppUserRepository repository;
    private final Clock clock;

    public CurrentUserService(AppUserRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * @param jwt das gepruefte Token der Anfrage
     * @return der Nutzer zu diesem Token, bei Bedarf neu angelegt
     */
    public AppUser resolve(Jwt jwt) {
        String subject = userIdOf(jwt);
        if (subject == null || subject.isBlank() || subject.length() > MAX_SUBJECT_LENGTH) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return repository.findByAuthSubject(subject).orElseGet(() -> create(subject));
    }

    /**
     * Okta schreibt ins Subject die E-Mail-Adresse, die sich aendern kann. Die feste Nutzer-ID steht
     * im Claim "uid". Fehlt er (andere Anbieter, Tests), gilt das Subject.
     */
    private static String userIdOf(Jwt jwt) {
        return jwt.hasClaim(OKTA_USER_ID_CLAIM) ? jwt.getClaimAsString(OKTA_USER_ID_CLAIM) : jwt.getSubject();
    }

    private AppUser create(String subject) {
        try {
            return repository.saveAndFlush(new AppUser(subject, Instant.now(clock)));
        } catch (DataIntegrityViolationException e) {
            // Zwei gleichzeitige erste Anfragen: Die andere hat den Nutzer gerade angelegt, also diesen nehmen
            return repository.findByAuthSubject(subject).orElseThrow(() -> e);
        }
    }
}
