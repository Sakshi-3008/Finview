package bank_decision_engine_backend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TransactionResponse(
        String transactionId,
        String sourceBank,
        String destinationBank,
        String sourceCountry,
        String destinationCountry,
        BigDecimal amount,
        String fromCurrency,
        String toCurrency,
        Integer settlementDeadlineHours,
        String priority,
        String routeId,
        String routeName,
        String routePath,
        BigDecimal fxRate,
        BigDecimal fxConversionCost,
        BigDecimal transferFee,
        BigDecimal intermediaryFee,
        BigDecimal effectiveCost,
        Integer estimatedSettlementTime,
        BigDecimal recipientAmount,
        BigDecimal exchangeRate,
        String settlement,
        String route,
        String bank,
        String correspondent,
        String operationalRisk,
        String status,
        LocalDateTime transactionDate,
        String notes,
        String paymentReference,
        String providerReference,
        String environmentMode,
        String providerName,
        String sandboxLabel,
        BigDecimal confirmedRecipientAmount,
        LocalDateTime settledAt,
        LocalDateTime failedAt,
        String feeCurrency,

        // Sender & US Recipient metadata (masked / safe)
        String senderName,
        String senderKycStatus,
        String senderAccountRef,
        String recipientName,
        String recipientType,
        String recipientBankName,
        String maskedAccountNumber,
        String maskedRoutingNumber,
        String recipientAddress,
        String payoutMethod,
        String recipientReference
) {
    /**
     * Backward-compatible constructor for 38-argument callers.
     */
    public TransactionResponse(
            String transactionId,
            String sourceBank,
            String destinationBank,
            String sourceCountry,
            String destinationCountry,
            BigDecimal amount,
            String fromCurrency,
            String toCurrency,
            Integer settlementDeadlineHours,
            String priority,
            String routeId,
            String routeName,
            String routePath,
            BigDecimal fxRate,
            BigDecimal fxConversionCost,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            BigDecimal effectiveCost,
            Integer estimatedSettlementTime,
            BigDecimal recipientAmount,
            BigDecimal exchangeRate,
            String settlement,
            String route,
            String bank,
            String correspondent,
            String operationalRisk,
            String status,
            LocalDateTime transactionDate,
            String notes,
            String paymentReference,
            String providerReference,
            String environmentMode,
            String providerName,
            String sandboxLabel,
            BigDecimal confirmedRecipientAmount,
            LocalDateTime settledAt,
            LocalDateTime failedAt,
            String feeCurrency
    ) {
        this(
                transactionId, sourceBank, destinationBank, sourceCountry, destinationCountry,
                amount, fromCurrency, toCurrency, settlementDeadlineHours, priority,
                routeId, routeName, routePath, fxRate, fxConversionCost,
                transferFee, intermediaryFee, effectiveCost, estimatedSettlementTime,
                recipientAmount, exchangeRate, settlement, route, bank,
                correspondent, operationalRisk, status, transactionDate, notes,
                paymentReference, providerReference, environmentMode, providerName,
                sandboxLabel, confirmedRecipientAmount, settledAt, failedAt, feeCurrency,
                null, null, null, null, null, null, null, null, null, null, null
        );
    }
    /**
     * Backward-compatible constructor for 29-argument callers.
     */
    public TransactionResponse(
            String transactionId,
            String sourceBank,
            String destinationBank,
            String sourceCountry,
            String destinationCountry,
            BigDecimal amount,
            String fromCurrency,
            String toCurrency,
            Integer settlementDeadlineHours,
            String priority,
            String routeId,
            String routeName,
            String routePath,
            BigDecimal fxRate,
            BigDecimal fxConversionCost,
            BigDecimal transferFee,
            BigDecimal intermediaryFee,
            BigDecimal effectiveCost,
            Integer estimatedSettlementTime,
            BigDecimal recipientAmount,
            BigDecimal exchangeRate,
            String settlement,
            String route,
            String bank,
            String correspondent,
            String operationalRisk,
            String status,
            LocalDateTime transactionDate,
            String notes
    ) {
        this(
                transactionId,
                sourceBank,
                destinationBank,
                sourceCountry,
                destinationCountry,
                amount,
                fromCurrency,
                toCurrency,
                settlementDeadlineHours,
                priority,
                routeId,
                routeName,
                routePath,
                fxRate,
                fxConversionCost,
                transferFee,
                intermediaryFee,
                effectiveCost,
                estimatedSettlementTime,
                recipientAmount,
                exchangeRate,
                settlement,
                route,
                bank,
                correspondent,
                operationalRisk,
                status,
                transactionDate,
                notes,
                transactionId, // paymentReference fallback
                null,          // providerReference
                "MOCK_SIMULATION", // environmentMode
                "Direct Bank Route", // providerName
                "SANDBOX / SIMULATION", // sandboxLabel
                recipientAmount, // confirmedRecipientAmount
                null,
                null,
                fromCurrency
        );
    }

    /**
     * Backward-compatible constructor for legacy 13-argument callers.
     */
    public TransactionResponse(
            String transactionId,
            BigDecimal amount,
            String fromCurrency,
            String toCurrency,
            BigDecimal transferFee,
            BigDecimal recipientAmount,
            BigDecimal exchangeRate,
            String settlement,
            String route,
            String bank,
            String correspondent,
            String status,
            LocalDateTime transactionDate
    ) {
        this(
                transactionId,
                bank, // fallback source/dest bank
                "US Bank",
                "India",
                "USA",
                amount,
                fromCurrency,
                toCurrency,
                24,
                "HIGH",
                "A",
                route,
                route,
                exchangeRate,
                BigDecimal.ZERO,
                transferFee,
                BigDecimal.ZERO,
                transferFee,
                24,
                recipientAmount,
                exchangeRate,
                settlement,
                route,
                bank,
                correspondent,
                "Low",
                status,
                transactionDate,
                "Standard routing"
        );
    }
}