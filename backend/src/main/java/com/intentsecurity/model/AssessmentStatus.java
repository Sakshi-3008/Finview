package com.intentsecurity.model;

/**
 * Lifecycle state of an Intent Security Assessment.
 *
 * <ul>
 *   <li>{@code NEEDS_VERIFICATION} — Initial assessment is uncertain; a targeted
 *       intervention has been selected.  The assessment is awaiting the customer
 *       response before a final recommendation can be issued.</li>
 *   <li>{@code COMPLETED} — A final recommendation has been produced.  The
 *       assessment may still receive an outcome label later.</li>
 * </ul>
 */
public enum AssessmentStatus {
    NEEDS_VERIFICATION,
    COMPLETED
}
