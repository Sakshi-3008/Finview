package bank_decision_engine_backend.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Append-only payment status history event.
 * Collection: payment_status_events
 *
 * Provides tamper-evident progression tracking of transactions.
 */
@Document(collection = "payment_status_events")
public class PaymentStatusEventEntity {

    @Id
    private String id;

    @Indexed
    private String bankId;

    @Indexed
    private String eventId;

    @Indexed
    private String transactionReference;

    private String previousStatus;

    @Indexed
    private String newStatus;

    /** Source: USER_INITIATED, MOCK_SIMULATOR, EXTERNAL_PROVIDER_POLL, EXTERNAL_PROVIDER_WEBHOOK */
    private String eventSource;

    private String description;
    private String providerEventReference;

    @Indexed
    private LocalDateTime timestamp;

    public PaymentStatusEventEntity() {}

    public PaymentStatusEventEntity(String eventId, String transactionReference, String previousStatus, String newStatus, String eventSource, String description, String providerEventReference, LocalDateTime timestamp) {
        this.eventId = eventId;
        this.transactionReference = transactionReference;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.eventSource = eventSource;
        this.description = description;
        this.providerEventReference = providerEventReference;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBankId() { return bankId; }
    public void setBankId(String bankId) { this.bankId = bankId; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public String getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(String previousStatus) { this.previousStatus = previousStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public String getEventSource() { return eventSource; }
    public void setEventSource(String eventSource) { this.eventSource = eventSource; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getProviderEventReference() { return providerEventReference; }
    public void setProviderEventReference(String providerEventReference) { this.providerEventReference = providerEventReference; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
