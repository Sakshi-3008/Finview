package bank_decision_engine_backend.model;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentRequest(
        String sourceBank,
        String destinationBank,
        String sourceCountry,
        String destinationCountry,

        @JsonAlias({"fromCurrency", "sourceCurrency"})
        String sourceCurrency,

        @JsonAlias({"toCurrency", "destinationCurrency"})
        String destinationCurrency,

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "1.0", message = "Transfer amount must be greater than 0")
        BigDecimal amount,

        @JsonAlias({"settlementDeadline", "deadlineHours", "settlementDeadlineHours"})
        Integer settlementDeadlineHours,

        String priority,

        List<PaymentRoute> routeOverrides
) {
    public PaymentRequest {
        if (sourceBank == null || sourceBank.isBlank()) {
            sourceBank = "Indian Bank";
        }
        if (destinationBank == null || destinationBank.isBlank()) {
            destinationBank = "US Bank";
        }
        if (sourceCountry == null || sourceCountry.isBlank()) {
            sourceCountry = "India";
        }
        if (destinationCountry == null || destinationCountry.isBlank()) {
            destinationCountry = "USA";
        }
        if (sourceCurrency == null || sourceCurrency.isBlank()) {
            sourceCurrency = "INR";
        }
        if (destinationCurrency == null || destinationCurrency.isBlank()) {
            destinationCurrency = "USD";
        }
        if (settlementDeadlineHours == null || settlementDeadlineHours <= 0) {
            settlementDeadlineHours = 24;
        }
        if (priority == null || priority.isBlank()) {
            priority = "HIGH";
        }
    }

    // Helper getters for compatibility
    public String fromCurrency() {
        return sourceCurrency;
    }

    public String toCurrency() {
        return destinationCurrency;
    }
}