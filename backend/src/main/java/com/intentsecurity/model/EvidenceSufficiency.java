package com.intentsecurity.model;

/**
 * Indicates how much usable evidence was available for an assessment.
 *
 * <p>This is an operational transparency metric, not a second ML model.
 * It tracks which of the six evidence groups (sender, transaction, behaviour,
 * beneficiary, network, context) were populated by the calling bank.
 *
 * <ul>
 *   <li>{@code HIGH}   — Most or all evidence groups present; assessment is well-grounded.</li>
 *   <li>{@code MEDIUM} — Core evidence present but some optional groups missing.</li>
 *   <li>{@code LOW}    — Significant evidence gaps; recommendation is tentative.</li>
 * </ul>
 */
public enum EvidenceSufficiency {
    HIGH,
    MEDIUM,
    LOW
}
