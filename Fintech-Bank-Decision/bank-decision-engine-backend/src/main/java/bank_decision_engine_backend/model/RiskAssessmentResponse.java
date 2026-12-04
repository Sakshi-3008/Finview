package bank_decision_engine_backend.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RiskAssessmentResponse(
        String assessmentId,
        String transactionReference,
        String ruleId,
        String ruleName,
        String severity,
        String riskLevel,
        String decision,
        String status,
        String stage,
        String explanation,
        String recommendedAction,
        String countryCorridor,
        BigDecimal amount,
        String currency,
        long durationMinutes,
        String resolutionStatus,
        String resolvedBy,
        LocalDateTime resolvedAt,
        LocalDateTime assessmentTimestamp
) {}
