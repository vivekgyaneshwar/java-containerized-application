package wealthmanagement.dashboard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import wealthmanagement.client.Client;
import wealthmanagement.client.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ClientRepository repository;

    public DashboardService(ClientRepository repository) {
        this.repository = repository;
    }

    public DashboardSummary getSummary() {
        List<Client> clients = repository.findAll();
        BigDecimal totalAssets = clients.stream()
                .map(Client::getTotalAssets)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal weightedReturn = totalAssets.signum() == 0
                ? BigDecimal.ZERO
                : clients.stream()
                        .map(client -> client.getTotalAssets().multiply(client.getYtdReturn()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(totalAssets, 2, RoundingMode.HALF_UP);
        LocalDate reviewCutoff = LocalDate.now().plusDays(30);
        long reviewsDue = clients.stream()
                .map(Client::getNextReview)
                .filter(date -> date != null && !date.isAfter(reviewCutoff))
                .count();
        List<Client> sortedClients = clients.stream()
                .sorted(Comparator.comparing(Client::getTotalAssets).reversed())
                .toList();

        return new DashboardSummary(
                clients.size(), totalAssets, weightedReturn, reviewsDue, sortedClients);
    }
}
