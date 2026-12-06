package wealthmanagement.client;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "clients")
public class Client {

    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String phone;

    private RiskProfile riskProfile;

    private ClientStatus status;

    private BigDecimal totalAssets;

    private BigDecimal ytdReturn;

    private LocalDate nextReview;

    private Instant createdAt;

    public Client() {
    }

    public Client(String name, String email, String phone, RiskProfile riskProfile,
                  ClientStatus status, BigDecimal totalAssets, BigDecimal ytdReturn,
                  LocalDate nextReview, Instant createdAt) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.riskProfile = riskProfile;
        this.status = status;
        this.totalAssets = totalAssets;
        this.ytdReturn = ytdReturn;
        this.nextReview = nextReview;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public RiskProfile getRiskProfile() {
        return riskProfile;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAssets() {
        return totalAssets;
    }

    public BigDecimal getYtdReturn() {
        return ytdReturn;
    }

    public LocalDate getNextReview() {
        return nextReview;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRiskProfile(RiskProfile riskProfile) {
        this.riskProfile = riskProfile;
    }

    public void setStatus(ClientStatus status) {
        this.status = status;
    }

    public void setTotalAssets(BigDecimal totalAssets) {
        this.totalAssets = totalAssets;
    }

    public void setYtdReturn(BigDecimal ytdReturn) {
        this.ytdReturn = ytdReturn;
    }

    public void setNextReview(LocalDate nextReview) {
        this.nextReview = nextReview;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
