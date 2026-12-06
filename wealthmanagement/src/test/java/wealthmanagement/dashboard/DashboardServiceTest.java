package wealthmanagement.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import wealthmanagement.client.Client;
import wealthmanagement.client.ClientRepository;
import wealthmanagement.client.ClientStatus;
import wealthmanagement.client.RiskProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ClientRepository repository;

    @Test
    void summaryUsesAssetWeightedReturnAndCountsOverdueReviews() {
        LocalDate today = LocalDate.now();
        Client larger = client("Avery Stone", "1000.00", "10.00", today.minusDays(1));
        Client smaller = client("Blake Quinn", "100.00", "0.00", today.plusDays(60));
        when(repository.findAll()).thenReturn(List.of(smaller, larger));

        DashboardSummary summary = new DashboardService(repository).getSummary();

        assertThat(summary.totalClients()).isEqualTo(2);
        assertThat(summary.totalAssets()).isEqualByComparingTo("1100.00");
        assertThat(summary.weightedYtdReturn()).isEqualByComparingTo("9.09");
        assertThat(summary.reviewsDue()).isEqualTo(1);
        assertThat(summary.clients()).containsExactly(larger, smaller);
    }

    @Test
    void emptyPortfolioHasZeroWeightedReturn() {
        when(repository.findAll()).thenReturn(List.of());

        DashboardSummary summary = new DashboardService(repository).getSummary();

        assertThat(summary.totalAssets()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.weightedYtdReturn()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(summary.reviewsDue()).isZero();
    }

    private Client client(String name, String assets, String ytdReturn, LocalDate nextReview) {
        return new Client(
                name,
                name.toLowerCase().replace(" ", ".") + "@example.test",
                "",
                RiskProfile.MODERATE,
                ClientStatus.ACTIVE,
                new BigDecimal(assets),
                new BigDecimal(ytdReturn),
                nextReview,
                Instant.EPOCH);
    }
}
