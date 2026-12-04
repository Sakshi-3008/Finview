package com.intentsecurity.exception;

/**
 * Thrown when an assessment document cannot be found by its assessmentId.
 *
 * <p>Mapped to HTTP 404 Not Found by
 * {@link GlobalExceptionHandler#handleAssessmentNotFound}.
 *
 * <p>Contrast with {@link IllegalArgumentException} (400 Bad Request) which
 * is used for malformed input; this exception specifically signals a valid
 * identifier that does not correspond to an existing resource.
 */
public class AssessmentNotFoundException extends RuntimeException {

    private final String assessmentId;

    public AssessmentNotFoundException(String assessmentId) {
        super("Assessment not found: " + assessmentId);
        this.assessmentId = assessmentId;
    }

    public String getAssessmentId() {
        return assessmentId;
    }
}
