package com.intentsecurity.exception;

/**
 * Thrown when a request body contains keywords that suggest an attempt to
 * submit authentication secrets (PINs, OTPs, CVVs, passwords).
 *
 * <p>This is a strict B2B API boundary enforcement: no authentication credentials
 * may ever pass through the Intent Security Service endpoints.
 *
 * <p>Mapped to HTTP 400 Bad Request by {@link GlobalExceptionHandler}.
 */
public class SecretPayloadException extends RuntimeException {

    private final String detectedKeyword;

    public SecretPayloadException(String detectedKeyword) {
        super("Request rejected: payload appears to contain a sensitive authentication " +
              "secret (detected keyword: '" + detectedKeyword + "'). " +
              "This service must never receive PINs, OTPs, CVVs, or passwords.");
        this.detectedKeyword = detectedKeyword;
    }

    public String getDetectedKeyword() {
        return detectedKeyword;
    }
}
