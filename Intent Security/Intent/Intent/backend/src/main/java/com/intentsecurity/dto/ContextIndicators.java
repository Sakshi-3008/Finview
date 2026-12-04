package com.intentsecurity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Explicit manipulation-context indicators submitted by the bank/channel layer.
 *
 * <p>These are observable situational flags that the bank or the customer
 * themselves have identified during the payment session.  They are evidence,
 * not proof: a {@code true} value raises the risk score; it does not
 * automatically declare fraud.  Similarly, all-{@code false} does not confirm
 * a legitimate payment.
 *
 * <p>All fields are nullable. {@code null} means the indicator was not captured
 * or not applicable — it is treated as UNKNOWN by the context rule engine,
 * not as {@code false}.
 *
 * <p>Supported manipulation context codes are defined in Section 5E of the spec.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContextIndicators {

    /**
     * Someone claiming to represent a bank, police, government body, or
     * other authority instructed the customer to make this payment.
     */
    private Boolean authorityImpersonation;

    /**
     * Someone told the customer that their current account or money is
     * unsafe and they need to transfer it elsewhere for protection.
     */
    private Boolean safeAccount;

    /**
     * Another person is currently instructing or guiding the customer
     * to initiate this specific payment in real time.
     */
    private Boolean externalInstruction;

    /**
     * The customer believes the payment must be completed immediately;
     * they expressed or showed signs of unusual time pressure.
     */
    private Boolean urgency;

    /**
     * The customer was asked to keep this payment confidential and not
     * discuss it with family, friends, or bank staff.
     */
    private Boolean secrecy;

    /**
     * The customer was promised a financial return, investment opportunity,
     * or profit in exchange for or as motivation for this payment.
     */
    private Boolean investmentPromise;

    /**
     * The customer is being instructed to make this payment via a remote
     * channel (phone call, screen share, remote-access application).
     */
    private Boolean remoteInstruction;

    /**
     * The customer received a communication (email, SMS, portal message)
     * directing them to send payment to a different account than previously
     * known (invoice or mandate redirection pattern).
     */
    private Boolean invoiceRedirection;

    /**
     * The customer is making this payment due to a claimed family emergency,
     * medical crisis, or distressing situation communicated by a third party.
     */
    private Boolean emergencyStory;

    /**
     * Convenience: returns {@code true} if at least one context indicator
     * is explicitly set to {@code true}.  Used by the context rule engine
     * to short-circuit checks when no context evidence is present.
     */
    public boolean hasAnyActiveIndicator() {
        return Boolean.TRUE.equals(authorityImpersonation)
                || Boolean.TRUE.equals(safeAccount)
                || Boolean.TRUE.equals(externalInstruction)
                || Boolean.TRUE.equals(urgency)
                || Boolean.TRUE.equals(secrecy)
                || Boolean.TRUE.equals(investmentPromise)
                || Boolean.TRUE.equals(remoteInstruction)
                || Boolean.TRUE.equals(invoiceRedirection)
                || Boolean.TRUE.equals(emergencyStory);
    }

    /**
     * Count of explicitly {@code true} context indicators in this request.
     * Used for context risk scoring — each active indicator adds weight.
     */
    public int countActiveIndicators() {
        int count = 0;
        if (Boolean.TRUE.equals(authorityImpersonation)) count++;
        if (Boolean.TRUE.equals(safeAccount))            count++;
        if (Boolean.TRUE.equals(externalInstruction))    count++;
        if (Boolean.TRUE.equals(urgency))                count++;
        if (Boolean.TRUE.equals(secrecy))                count++;
        if (Boolean.TRUE.equals(investmentPromise))      count++;
        if (Boolean.TRUE.equals(remoteInstruction))      count++;
        if (Boolean.TRUE.equals(invoiceRedirection))     count++;
        if (Boolean.TRUE.equals(emergencyStory))         count++;
        return count;
    }
}
