package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * Persisted Settlement Option.
 * Collection: settlement_options
 *
 * Stores configured settlement methods and constraints. Does not invent guaranteed settlement times.
 */
@Document(collection = "settlement_options")
public class SettlementOptionEntity {

    @Id
    private String id;

    @Indexed(unique = true)
    private String settlementName;

    private String description;
    private BigDecimal fee;
    private String feeCurrency;
    private int estimatedDays;
    private String cutoffTimeUtc;
    private boolean enabled;

    public SettlementOptionEntity() {}

    public SettlementOptionEntity(String settlementName, String description, BigDecimal fee, String feeCurrency, int estimatedDays, String cutoffTimeUtc, boolean enabled) {
        this.settlementName = settlementName;
        this.description = description;
        this.fee = fee;
        this.feeCurrency = feeCurrency;
        this.estimatedDays = estimatedDays;
        this.cutoffTimeUtc = cutoffTimeUtc;
        this.enabled = enabled;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSettlementName() { return settlementName; }
    public void setSettlementName(String settlementName) { this.settlementName = settlementName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public String getFeeCurrency() { return feeCurrency; }
    public void setFeeCurrency(String feeCurrency) { this.feeCurrency = feeCurrency; }

    public int getEstimatedDays() { return estimatedDays; }
    public void setEstimatedDays(int estimatedDays) { this.estimatedDays = estimatedDays; }

    public String getCutoffTimeUtc() { return cutoffTimeUtc; }
    public void setCutoffTimeUtc(String cutoffTimeUtc) { this.cutoffTimeUtc = cutoffTimeUtc; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
