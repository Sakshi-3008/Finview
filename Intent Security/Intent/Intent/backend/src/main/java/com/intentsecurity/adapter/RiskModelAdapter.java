package com.intentsecurity.adapter;

import com.intentsecurity.dto.DerivedFeatures;

import java.util.Map;

/**
 * Port interface for the ML risk model adapter.
 *
 * <h2>Adapter pattern rationale</h2>
 * The Intent Security Service treats the ML model as an interchangeable
 * component behind this interface.  The production implementation calls an
 * external XGBoost microservice (REST/gRPC) or evaluates an ONNX model
 * in-process.  The development/mock implementation provides a calibrated
 * heuristic so the rest of the service works without any external dependency.
 *
 * <p>Swapping implementations requires only changing the active Spring
 * {@code @Component} without modifying {@link com.intentsecurity.service.RiskFusionService}.
 *
 * <h2>Contract</h2>
 * <ul>
 *   <li>{@link #predict} must never throw on missing features — it must
 *       handle nulls gracefully and return a conservative (non-zero) probability
 *       to reflect elevated uncertainty when evidence is absent.</li>
 *   <li>The returned {@link ModelPrediction#probability()} must be in [0.0, 1.0].</li>
 *   <li>The {@link ModelPrediction#modelType()} string must be honest: always
 *       clearly distinguish live model results from mock/heuristic results.</li>
 * </ul>
 */
public interface RiskModelAdapter {

    /**
     * Runs the ML model on the derived feature set for one assessment.
     *
     * @param features all derived features from {@link com.intentsecurity.service.FeatureService};
     *                 individual fields may be null (UNAVAILABLE)
     * @return a {@link ModelPrediction} containing the scam-risk probability
     *         and pseudo-SHAP feature contributions for explainability
     */
    ModelPrediction predict(DerivedFeatures features);

    // =======================================================================
    //  Result record
    // =======================================================================

    /**
     * Immutable result produced by the ML model adapter.
     *
     * @param probability         scam-risk probability [0.0–1.0].
     *                            Higher values indicate stronger evidence consistent
     *                            with APP-scam circumstances.
     * @param modelType           human-readable model type identifier
     *                            (e.g., "MOCK_HEURISTIC", "XGBOOST_REST", "ONNX_RUNTIME").
     *                            Stored in the Assessment audit record.
     * @param modelVersion        version string of the model/adapter
     *                            (e.g., "mock-heuristic-v1.0", "xgb-v2.3.1").
     *                            Must match {@link com.intentsecurity.config.RiskConfig#getModelVersion()}.
     * @param featureContributions pseudo-SHAP contribution map: feature name → contribution value.
     *                            Positive values increase risk; negative values decrease it.
     *                            Used by the explanation service to generate human-readable reasons.
     *                            May be empty; never null.
     */
    record ModelPrediction(
            double probability,
            String modelType,
            String modelVersion,
            Map<String, Double> featureContributions
    ) {
        /**
         * Validates the probability is within expected bounds.
         * Records in Java 16+ execute their compact constructor on every creation.
         */
        public ModelPrediction {
            if (probability < 0.0 || probability > 1.0) {
                throw new IllegalArgumentException(
                    "ModelPrediction.probability must be in [0.0, 1.0], got: " + probability);
            }
            if (featureContributions == null) {
                throw new IllegalArgumentException("featureContributions must not be null");
            }
        }
    }
}
