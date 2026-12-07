package wealthmanagement.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "wealthmanagement.security")
public record AdvisorCredentials(
        @NotBlank String username,
        @NotBlank @Size(min = 12) String password) {
}
