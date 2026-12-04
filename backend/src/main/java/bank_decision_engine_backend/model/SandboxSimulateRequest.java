package bank_decision_engine_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body for the sandbox status simulation endpoint.
 * Allows advancing a PROCESSING sandbox payment to SANDBOX_COMPLETED or SANDBOX_FAILED.
 *
 * <p>Used for demonstration and testing only. Not present in a real payment provider integration.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SandboxSimulateRequest(

        /** The SBX- prefixed payment reference to advance. */
        @NotBlank(message = "paymentReference is required")
        String paymentReference,

        /**
         * Target status. Allowed: "SANDBOX_COMPLETED" or "SANDBOX_FAILED".
         * "SANDBOX_COMPLETED" does not credit any real bank account.
         */
        @NotBlank(message = "targetStatus is required")
        String targetStatus
) {}
