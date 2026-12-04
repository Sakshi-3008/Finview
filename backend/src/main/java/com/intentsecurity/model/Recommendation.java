package com.intentsecurity.model;

/**
 * Operational recommendation returned to the calling bank / payment system.
 *
 * <p>The bank retains full operational authority; this service provides
 * evidence-based guidance, not a binding payment block.
 *
 * <ul>
 *   <li>{@code PROCEED}      — Risk is low; no additional action recommended.</li>
 *   <li>{@code VERIFY}       — Risk is uncertain; present the recommended intervention
 *                              question to the customer before proceeding.</li>
 *   <li>{@code HOLD}         — Risk is high; recommend holding funds pending review.</li>
 *   <li>{@code HUMAN_REVIEW} — Multiple strong risk signals; escalate to a fraud
 *                              analyst immediately.</li>
 * </ul>
 */
public enum Recommendation {
    PROCEED,
    VERIFY,
    HOLD,
    HUMAN_REVIEW
}
