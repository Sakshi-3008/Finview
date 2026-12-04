package com.intentsecurity.service;

import com.intentsecurity.dto.RoleExplanationResponse;
import com.intentsecurity.dto.UserRole;
import com.intentsecurity.model.Assessment;
import com.intentsecurity.model.Assessment.Reason;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service that generates role‑aware explanations for an {@link Assessment}.
 */
@Component
public class ExplanationService {

    public RoleExplanationResponse generateExplanation(Assessment assessment, UserRole role) {
        List<Reason> allReasons = assessment.getReasons();
        String summary;
        Map<String, Object> details = new HashMap<>();
        switch (role) {
            case CUSTOMER:
                summary = "Your payment requires verification to protect you from potential fraud. Please confirm the transaction details with your bank before proceeding.";
                List<Reason> customerReasons = allReasons.stream()
                        .filter(r -> r.getCode() != null && !r.getCode().startsWith("INTERNAL_"))
                        .collect(Collectors.toList());
                return new RoleExplanationResponse(UserRole.CUSTOMER, summary, customerReasons, Map.of());
            case ANALYST:
                summary = String.format("Risk assessment score %d (level %s).", assessment.getInitialRisk(), assessment.getRiskLevel());
                details.put("initialRisk", assessment.getInitialRisk());
                details.put("updatedRisk", assessment.getUpdatedRisk());
                details.put("components", assessment.getComponents());
                details.put("derivedFeatures", assessment.getDerivedFeatures());
                return new RoleExplanationResponse(UserRole.ANALYST, summary, allReasons, details);
            case AUDITOR:
                summary = "Audit trail for assessment " + assessment.getAssessmentId();
                details.put("createdAt", assessment.getCreatedAt());
                details.put("updatedAt", assessment.getUpdatedAt());
                details.put("modelVersion", assessment.getModelVersion());
                details.put("ruleVersion", assessment.getRuleVersion());
                details.put("derivedFeatures", assessment.getDerivedFeatures());
                return new RoleExplanationResponse(UserRole.AUDITOR, summary, allReasons, details);
            default:
                return generateExplanation(assessment, UserRole.ANALYST);
        }
    }
}
