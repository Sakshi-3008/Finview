package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Persisted Payment Route configuration.
 * Collection: payment_routes
 *
 * Keeps route configuration and capacity distinct from transaction records.
 */
@Document(collection = "payment_routes")
public class PaymentRouteEntity {

    @Id
    private String id;

    @Indexed(unique = true)
    private String routeId;

    private String routeName;
    private String sourceBank;
    private String destinationBank;
    private List<String> intermediaryBanks;
    private String routePath;

    private String sourceCurrency;
    private String destinationCurrency;

    private BigDecimal fxRate;
    private BigDecimal transactionFee;
    private BigDecimal intermediaryFee;
    private int estimatedSettlementTimeHours;
    private BigDecimal routeCapacity;
    private boolean available;
    private String operationalRisk;

    private LocalDateTime updatedAt;

    public PaymentRouteEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRouteId() { return routeId; }
    public void setRouteId(String routeId) { this.routeId = routeId; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getSourceBank() { return sourceBank; }
    public void setSourceBank(String sourceBank) { this.sourceBank = sourceBank; }

    public String getDestinationBank() { return destinationBank; }
    public void setDestinationBank(String destinationBank) { this.destinationBank = destinationBank; }

    public List<String> getIntermediaryBanks() { return intermediaryBanks; }
    public void setIntermediaryBanks(List<String> intermediaryBanks) { this.intermediaryBanks = intermediaryBanks; }

    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }

    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }

    public String getDestinationCurrency() { return destinationCurrency; }
    public void setDestinationCurrency(String destinationCurrency) { this.destinationCurrency = destinationCurrency; }

    public BigDecimal getFxRate() { return fxRate; }
    public void setFxRate(BigDecimal fxRate) { this.fxRate = fxRate; }

    public BigDecimal getTransactionFee() { return transactionFee; }
    public void setTransactionFee(BigDecimal transactionFee) { this.transactionFee = transactionFee; }

    public BigDecimal getIntermediaryFee() { return intermediaryFee; }
    public void setIntermediaryFee(BigDecimal intermediaryFee) { this.intermediaryFee = intermediaryFee; }

    public int getEstimatedSettlementTimeHours() { return estimatedSettlementTimeHours; }
    public void setEstimatedSettlementTimeHours(int estimatedSettlementTimeHours) { this.estimatedSettlementTimeHours = estimatedSettlementTimeHours; }

    public BigDecimal getRouteCapacity() { return routeCapacity; }
    public void setRouteCapacity(BigDecimal routeCapacity) { this.routeCapacity = routeCapacity; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public String getOperationalRisk() { return operationalRisk; }
    public void setOperationalRisk(String operationalRisk) { this.operationalRisk = operationalRisk; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
