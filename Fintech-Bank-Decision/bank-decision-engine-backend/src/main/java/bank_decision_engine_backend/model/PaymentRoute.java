package bank_decision_engine_backend.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentRoute(
        String routeId,
        String routeName,
        String sourceBank,
        String destinationBank,
        List<String> intermediaryBanks,
        String routePath,
        String sourceCurrency,
        String destinationCurrency,
        BigDecimal fxRate,
        BigDecimal transactionFee,
        BigDecimal intermediaryFee,
        int estimatedSettlementTime,
        BigDecimal routeCapacity,
        @JsonAlias({"routeAvailability", "available"})
        boolean available,
        String operationalRisk,
        String operationalStatus,
        BigDecimal riskPenalty
) {
    public PaymentRoute(
            String routeId,
            String routeName,
            String sourceBank,
            String destinationBank,
            List<String> intermediaryBanks,
            String routePath,
            String sourceCurrency,
            String destinationCurrency,
            BigDecimal fxRate,
            BigDecimal transactionFee,
            BigDecimal intermediaryFee,
            int estimatedSettlementTime,
            BigDecimal routeCapacity,
            boolean available,
            String operationalRisk,
            String operationalStatus
    ) {
        this(
                routeId,
                routeName,
                sourceBank,
                destinationBank,
                intermediaryBanks,
                routePath,
                sourceCurrency,
                destinationCurrency,
                fxRate,
                transactionFee,
                intermediaryFee,
                estimatedSettlementTime,
                routeCapacity,
                available,
                operationalRisk,
                operationalStatus,
                defaultRiskPenalty(operationalRisk)
        );
    }

    public boolean routeAvailability() {
        return available;
    }

    private static BigDecimal defaultRiskPenalty(String risk) {
        if (risk == null) return new BigDecimal("250.00");
        return switch (risk.trim().toUpperCase()) {
            case "LOW" -> new BigDecimal("150.00");
            case "MEDIUM" -> new BigDecimal("450.00");
            case "HIGH" -> new BigDecimal("900.00");
            default -> new BigDecimal("250.00");
        };
    }
}
