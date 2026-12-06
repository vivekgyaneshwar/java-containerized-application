package wealthmanagement.dashboard;

import java.math.BigDecimal;
import java.util.List;

import wealthmanagement.client.Client;

public record DashboardSummary(
        long totalClients,
        BigDecimal totalAssets,
        BigDecimal weightedYtdReturn,
        long reviewsDue,
        List<Client> clients) {
}
