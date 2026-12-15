package de.htwberlin.fitness_tracker.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/**
 * Zusaetzliche Pruefung jedes Tokens, nach Signatur, Aussteller, Audience und Ablaufzeit.
 * Angenommen werden nur Tokens, die
 * - unsere eigene Okta-App ausgestellt hat (Claim "cid" = AUTH_CLIENT_ID). Andere Apps auf demselben
 *   Okta-Server, etwa eine Machine-to-Machine-App, bekommen Tokens mit derselben Audience; die sollen hier nicht gelten.
 * - eine feste Nutzer-ID enthalten (Claim "uid"). Daran erkennt CurrentUserService den Nutzer.
 *
 * Spring Boot haengt jede Bean dieses Typs automatisch an die Token-Pruefung an. Schlaegt sie fehl, gibt es 401.
 */
@Component
public class OktaTokenValidator implements OAuth2TokenValidator<Jwt> {

    static final String CLIENT_ID_CLAIM = "cid";
    static final String USER_ID_CLAIM = "uid";

    private final String clientId;

    public OktaTokenValidator(@Value("${app.auth.client-id}") String clientId) {
        this.clientId = clientId;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        if (!clientId.equals(jwt.getClaimAsString(CLIENT_ID_CLAIM))) {
            return failure("Das Token stammt nicht von der Fitness-Tracker-App");
        }
        String userId = jwt.getClaimAsString(USER_ID_CLAIM);
        if (userId == null || userId.isBlank()) {
            return failure("Dem Token fehlt die Nutzer-ID");
        }
        return OAuth2TokenValidatorResult.success();
    }

    private static OAuth2TokenValidatorResult failure(String description) {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, description, null));
    }
}
