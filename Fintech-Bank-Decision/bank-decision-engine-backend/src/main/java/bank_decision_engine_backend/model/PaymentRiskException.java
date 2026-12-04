package bank_decision_engine_backend.model;

/**
 * Thrown when a cross-border payment attempt is blocked or held for review by the compliance risk gate.
 * Extends {@link IllegalStateException} for seamless backward compatibility.
 */
public class PaymentRiskException extends IllegalStateException {

    private final String decision; // "BLOCK" or "REVIEW"
    private final String ruleId;
    private final String ruleName;
    private final String assessmentId;

    public PaymentRiskException(String decision, String ruleId, String ruleName, String explanation, String assessmentId) {
        super(explanation);
        this.decision = decision;
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.assessmentId = assessmentId;
    }

    public String getDecision() {
        return decision;
    }

    public String getRuleId() {
        return ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getAssessmentId() {
        return assessmentId;
    }

    public String getExplanation() {
        return getMessage();
    }

    public boolean isBlock() {
        return "BLOCK".equalsIgnoreCase(decision);
    }

    public boolean isReview() {
        return "REVIEW".equalsIgnoreCase(decision);
    }
}
