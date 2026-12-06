package wealthmanagement.api;

import java.util.List;

import wealthmanagement.client.Client;
import wealthmanagement.client.ClientRequest;
import wealthmanagement.client.ClientService;
import wealthmanagement.dashboard.DashboardService;
import wealthmanagement.dashboard.DashboardSummary;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ClientService clientService;
    private final DashboardService dashboardService;

    public ApiController(ClientService clientService, DashboardService dashboardService) {
        this.clientService = clientService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public DashboardSummary dashboard() {
        return dashboardService.getSummary();
    }

    @GetMapping("/clients")
    public List<Client> clients() {
        return clientService.findAll();
    }

    @GetMapping("/clients/{id}")
    public Client client(@PathVariable String id) {
        return clientService.findById(id);
    }

    @PostMapping("/clients")
    @ResponseStatus(HttpStatus.CREATED)
    public Client createClient(@Valid @RequestBody ClientRequest request) {
        return clientService.create(request);
    }

    @PutMapping("/clients/{id}")
    public Client updateClient(@PathVariable String id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request);
    }

    @DeleteMapping("/clients/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(@PathVariable String id) {
        clientService.delete(id);
    }
}
