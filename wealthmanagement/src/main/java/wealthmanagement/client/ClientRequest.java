package wealthmanagement.client;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 40) String phone,
        @NotNull RiskProfile riskProfile,
        @NotNull ClientStatus status,
        @NotNull @DecimalMin("0.00") @Digits(integer = 15, fraction = 2) BigDecimal totalAssets,
        @NotNull @Digits(integer = 4, fraction = 2) BigDecimal ytdReturn,
        LocalDate nextReview) {
}
