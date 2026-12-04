package com.intentsecurity.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Externally calibratable risk thresholds and fusion weights for the
 * Intent Security Service.
 *
 * <h2>Configuration source</h2>
 * All values are bound from {@code application.yml} under the prefix
 * {@code intent.risk}.  Sensible defaults are provided so the service
 * runs in standalone/development mode with no additional configuration.
 *
 * <h2>Calibration note</h2>
 * The initial default weights and thresholds are reasonable starting points
 * for development and academic demonstration.  They are <strong>NOT</strong>
 * claimed to be scientifically optimal.  Operational thresholds and fusion
 * weights MUST be selected and validated using labelled transaction data
 * (precision/recall/PR-AUC calibration) before any production deployment.
 *
 * <h2>Weight constraint</h2>
 * The four component weights ({@code mlWeight}, {@code statisticalWeight},
 * {@code contextWeight}, {@code beneficiaryWeight}) must sum to approximately
 * 1.0.  This is validated at startup by {@link #validateWeights()}.
 *
 * <p>Example {@code application.yml}:
 * <pre>
 * intent:
 *   risk:
 *     low-threshold: 30
 *     medium-threshold: 60
 *     high-threshold: 80
 *     critical-threshold: 90
 *     ml-weight: 0.35
 *     statistical-weight: 0.25
 *     context-weight: 0.25
 *     beneficiary-weight: 0.15
 *     model-version: "mock-heuristic-v1.0"
 *     rule-version: "rules-v1.0"
 * </pre>
 */
@Configuration
@ConfigurationProperties(prefix = "intent.risk")
@Validated
@Data
@Slf4j
public class RiskConfig {

    // =======================================================================
    //  Risk band thresholds  (intentRisk 0 – 100)
    // =======================================================================

    /**
     * Maximum intent risk score classified as {@code LOW}.
     * Scores below this value → PROCEED recommendation.
     * Default: 30.
     */
    @Min(0) @Max(100) @NotNull
    private Integer lowThreshold = 30;

    /**
     * Maximum intent risk score classified as {@code MEDIUM}.
     * Scores in [{@code lowThreshold}, {@code mediumThreshold}) → VERIFY recommendation.
     * Default: 60.
     */
    @Min(0) @Max(100) @NotNull
    private Integer mediumThreshold = 60;

    /**
     * Maximum intent risk score classified as {@code HIGH}.
     * Scores in [{@code mediumThreshold}, {@code highThreshold}) → HOLD recommendation.
     * Default: 80.
     */
    @Min(0) @Max(100) @NotNull
    private Integer highThreshold = 80;

    /**
     * Minimum intent risk score classified as {@code CRITICAL}.
     * Scores >= {@code criticalThreshold} → HUMAN_REVIEW recommendation.
     * Default: 90.
     *
     * <p>Note: {@code criticalThreshold} must be >= {@code highThreshold}.
     * Values in [{@code highThreshold}, {@code criticalThreshold}) → HIGH band.
     */
    @Min(0) @Max(100) @NotNull
    private Integer criticalThreshold = 90;

    // =======================================================================
    //  Statistical risk internal sub-thresholds
    // =======================================================================

    /**
     * Normalised amount deviation above which a HIGH_AMOUNT_DEVIATION reason
     * is generated.  Unit: normalised [0–1] (after capping at 10× MAD).
     * Default: 0.50 (≈ 5× MAD raw deviation).
     */
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double highAmountDeviationThreshold = 0.50;

    /**
     * Balance transfer ratio above which a HIGH_BALANCE_RATIO reason is generated.
     * Default: 0.70 (customer transferring ≥ 70% of available balance).
     */
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double highBalanceRatioThreshold = 0.70;

    /**
     * Confirmation-time deviation above which a UNUSUAL_CONFIRMATION_TIME reason
     * is generated.  Default: 0.60.
     */
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double highConfirmationTimeDeviationThreshold = 0.60;

    /**
     * 24-hour transaction velocity above which a HIGH_VELOCITY reason is generated.
     * Default: 5 (more than 5 transactions in 24h for a customer whose typical is ~1–2).
     */
    @Min(1)
    private Integer highVelocityThreshold = 5;

    // =======================================================================
    //  Beneficiary risk internal sub-thresholds
    // =======================================================================

    /**
     * Beneficiary risk score (0–1) above which a HIGH_BENEFICIARY_RISK reason
     * is added.  Default: 0.60.
     */
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double highBeneficiaryRiskScoreThreshold = 0.60;

    /**
     * New-sender ratio for a beneficiary above which a HIGH_NEW_SENDER_RATIO
     * reason is added.  Default: 0.75 (75% of senders to this account are first-time).
     */
    @DecimalMin("0.0") @DecimalMax("1.0")
    private Double highNewSenderRatioThreshold = 0.75;

    /**
     * Beneficiary incoming velocity (transactions in 24h) above which a
     * HIGH_BENEFICIARY_VELOCITY reason is added.  Default: 10.
     */
    @Min(1)
    private Integer highBeneficiaryVelocityThreshold = 10;

    // =======================================================================
    //  Fusion weights  (must sum to ≈ 1.0)
    // =======================================================================

    /**
     * Weight applied to the ML component risk score in the fused score.
     * Default: 0.35.
     */
    @DecimalMin("0.0") @DecimalMax("1.0") @NotNull
    private Double mlWeight = 0.35;

    /**
     * Weight applied to the statistical deviation component score.
     * Default: 0.25.
     */
    @DecimalMin("0.0") @DecimalMax("1.0") @NotNull
    private Double statisticalWeight = 0.25;

    /**
     * Weight applied to the manipulation-context component score.
     * Default: 0.25.
     */
    @DecimalMin("0.0") @DecimalMax("1.0") @NotNull
    private Double contextWeight = 0.25;

    /**
     * Weight applied to the beneficiary network / relationship component score.
     * Default: 0.15.
     */
    @DecimalMin("0.0") @DecimalMax("1.0") @NotNull
    private Double beneficiaryWeight = 0.15;

    // =======================================================================
    //  Context risk scoring knobs
    // =======================================================================

    /**
     * Base score (0–100) added to the context risk component when at least
     * one manipulation context indicator is active.  Default: 25.
     */
    @Min(0) @Max(100)
    private Integer contextBaseScore = 25;

    /**
     * Additional score added per active context indicator beyond the first.
     * Default: 12.
     */
    @Min(0) @Max(100)
    private Integer contextScorePerAdditionalIndicator = 12;

    /**
     * Extra boost applied when the combination of {@code safeAccount} AND
     * {@code urgency} is active simultaneously (classic safe-account + urgency
     * scam pattern).  Default: 20.
     */
    @Min(0) @Max(100)
    private Integer safeAccountUrgencyBoost = 20;

    /**
     * Extra boost applied when {@code authorityImpersonation} AND
     * {@code externalInstruction} are simultaneously active.  Default: 15.
     */
    @Min(0) @Max(100)
    private Integer authorityExternalInstructionBoost = 15;

    // =======================================================================
    //  Versioning
    // =======================================================================

    /**
     * Version string of the currently active ML model or mock adapter.
     * Stored in every Assessment document for auditability.
     * Default: "mock-heuristic-v1.0".
     */
    private String modelVersion = "mock-heuristic-v1.0";

    /**
     * Version string of the currently active intervention / context rule set.
     * Stored in every Assessment document for auditability.
     * Default: "rules-v1.0".
     */
    private String ruleVersion = "rules-v1.0";

    // =======================================================================
    //  Startup validation
    // =======================================================================

    /**
     * Validates that the four fusion weights sum to approximately 1.0 (within
     * a 0.01 tolerance to account for floating-point representation).
     *
     * <p>Also validates that threshold ordering is monotonically increasing.
     * Logs a warning rather than throwing on startup to allow the service to
     * boot with misconfigured weights in non-production environments.
     */
    @PostConstruct
    public void validateWeights() {
        double weightSum = mlWeight + statisticalWeight + contextWeight + beneficiaryWeight;
        if (Math.abs(weightSum - 1.0) > 0.01) {
            log.warn(
                "CONFIGURATION WARNING: Fusion weights do not sum to 1.0. " +
                "mlWeight={} + statisticalWeight={} + contextWeight={} + beneficiaryWeight={} = {} " +
                "(expected 1.0). This will produce a biased intentRiskScore. " +
                "Please calibrate weights in application.yml.",
                mlWeight, statisticalWeight, contextWeight, beneficiaryWeight, weightSum
            );
        } else {
            log.info("RiskConfig: fusion weights validated (sum={}).", weightSum);
        }

        if (!(lowThreshold < mediumThreshold && mediumThreshold < highThreshold
                && highThreshold <= criticalThreshold)) {
            log.warn(
                "CONFIGURATION WARNING: Risk thresholds are not monotonically increasing. " +
                "low={}, medium={}, high={}, critical={}",
                lowThreshold, mediumThreshold, highThreshold, criticalThreshold
            );
        } else {
            log.info("RiskConfig: thresholds validated (low={}, medium={}, high={}, critical={}).",
                lowThreshold, mediumThreshold, highThreshold, criticalThreshold);
        }

        log.info("RiskConfig: modelVersion='{}', ruleVersion='{}'.", modelVersion, ruleVersion);
    }
}
