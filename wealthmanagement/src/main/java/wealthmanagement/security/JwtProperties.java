package wealthmanagement.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "wealthmanagement.security.jwt")
public record JwtProperties(
        @NotBlank String issuerUri,
        @NotBlank String audience,
        @NotBlank String requiredScope) {
}
