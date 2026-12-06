package wealthmanagement.client;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public List<Client> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    public Client findById(String id) {
        return repository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }

    public Client create(ClientRequest request) {
        if (repository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        return repository.save(toClient(request, Instant.now()));
    }

    public Client update(String id, ClientRequest request) {
        Client existing = findById(id);
        if (repository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new DuplicateEmailException(request.email());
        }
        Client updated = toClient(request, existing.getCreatedAt());
        updated.setId(id);
        return repository.save(updated);
    }

    public void delete(String id) {
        Client existing = findById(id);
        repository.delete(existing);
    }

    private Client toClient(ClientRequest request, Instant createdAt) {
        return new Client(
                request.name().trim(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.phone() == null ? "" : request.phone().trim(),
                request.riskProfile(),
                request.status(),
                request.totalAssets(),
                request.ytdReturn(),
                request.nextReview(),
                createdAt);
    }
}
