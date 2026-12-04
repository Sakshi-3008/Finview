package bank_decision_engine_backend.model;

import java.time.LocalDateTime;

public record PaymentRisk(

        String transactionId,

        String stage,

        String riskLevel,

        String status,

        String reason,

        String recommendedAction,

        long durationMinutes,

        LocalDateTime lastUpdated

) {
}