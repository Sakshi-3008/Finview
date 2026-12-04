package bank_decision_engine_backend.model;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TransactionRequest(
        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be positive")
        BigDecimal amount,

        @JsonAlias({"sourceBank", "fromBank"})
        String sourceBank,

        @JsonAlias({"destinationBank", "toBank", "bank"})
        String destinationBank,

        String sourceCountry,
        String destinationCountry,

        @JsonAlias({"sourceCurrency", "fromCurrency"})
        String fromCurrency,

        @JsonAlias({"destinationCurrency", "toCurrency"})
        String toCurrency,

        @JsonAlias({"settlementDeadlineHours", "deadlineHours"})
        Integer settlementDeadlineHours,

        String priority,

        String routeId,
        String routeName,
        String routePath,
        BigDecimal fxRate,
        BigDecimal fxConversionCost,

        @JsonAlias({"transactionFee", "transferFee"})
        BigDecimal transferFee,

        BigDecimal intermediaryFee,
        BigDecimal effectiveCost,
        Integer estimatedSettlementTime,
        BigDecimal recipientAmount,

        String country,
        String purpose,
        String settlement,
        String route,
        String bank,
        String correspondent,
        BigDecimal exchangeRate,
        String operationalRisk,
        String status,
        String notes
) {
    public TransactionRequest {
        if (sourceBank == null || sourceBank.isBlank()) {
            sourceBank = (bank != null && !bank.isBlank()) ? bank : "Indian Bank";
        }
        if (destinationBank == null || destinationBank.isBlank()) {
            destinationBank = "US Bank";
        }
        if (sourceCountry == null || sourceCountry.isBlank()) {
            sourceCountry = (country != null && !country.isBlank()) ? country : "India";
        }
        if (destinationCountry == null || destinationCountry.isBlank()) {
            destinationCountry = "USA";
        }
        if (fromCurrency == null || fromCurrency.isBlank()) {
            fromCurrency = "INR";
        }
        if (toCurrency == null || toCurrency.isBlank()) {
            toCurrency = "USD";
        }
        if (settlementDeadlineHours == null || settlementDeadlineHours <= 0) {
            settlementDeadlineHours = 24;
        }
        if (priority == null || priority.isBlank()) {
            priority = "HIGH";
        }
        if (settlement == null || settlement.isBlank()) {
            settlement = "SWIFT";
        }
        if (route == null || route.isBlank()) {
            route = (routeName != null && !routeName.isBlank()) ? routeName : "Correspondent Bank";
        }
        if (bank == null || bank.isBlank()) {
            bank = destinationBank;
        }
        if (correspondent == null || correspondent.isBlank()) {
            correspondent = (routePath != null && !routePath.isBlank()) ? routePath : "Standard Intermediary";
        }
        if (exchangeRate == null && fxRate != null) {
            exchangeRate = fxRate;
        } else if (exchangeRate == null) {
            exchangeRate = new BigDecimal("83.10");
        }
        if (status == null || status.isBlank()) {
            status = "CONFIRMED";
        }
    }
}