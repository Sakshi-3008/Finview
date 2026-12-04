package com.intentsecurity.model;

/**
 * Calibrated risk band for an Intent Security Assessment.
 *
 * <p>Thresholds mapping integer {@code intentRisk} (0–100) to a RiskLevel are
 * stored in {@code risk.config} and must NOT be hard-coded here.
 *
 * <ul>
 *   <li>{@code LOW}      — Evidence consistent with normal behaviour; recommend PROCEED.</li>
 *   <li>{@code MEDIUM}   — Uncertain; targeted intervention may be appropriate.</li>
 *   <li>{@code HIGH}     — Strong manipulation indicators; recommend HOLD / HUMAN_REVIEW.</li>
 *   <li>{@code CRITICAL} — Multiple converging high-confidence signals; escalate immediately.</li>
 * </ul>
 */
public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
