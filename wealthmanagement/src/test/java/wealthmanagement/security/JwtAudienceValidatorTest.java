package wealthmanagement.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class JwtAudienceValidatorTest {

    private final JwtAudienceValidator validator = new JwtAudienceValidator("wealthmanagement-api");

    @Test
    void acceptsTokenContainingExpectedAudience() {
        assertThat(validator.validate(jwt(List.of("other-api", "wealthmanagement-api"))).hasErrors())
                .isFalse();
    }

    @Test
    void rejectsTokenWithoutExpectedAudience() {
        assertThat(validator.validate(jwt(List.of("other-api"))).hasErrors())
                .isTrue();
    }

    private Jwt jwt(List<String> audience) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .claim("aud", audience)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
    }
}
